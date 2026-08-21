package com.privateer.orchestration;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.model.HostConfig;

import com.github.dockerjava.core.DefaultDockerClientConfig;
import com.github.dockerjava.core.DockerClientImpl;
import com.github.dockerjava.httpclient5.ApacheDockerHttpClient;
import com.github.dockerjava.transport.DockerHttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
public class DockerOrchestrationService {

    private static final Logger log = LoggerFactory.getLogger(DockerOrchestrationService.class);

    private final OrchestrationRepository orchestrationRepository;
    private final BuildRepository buildRepository;
    private final InstanceRepository instanceRepository;
    private final DockerClient dockerClient;

    public DockerOrchestrationService(
            OrchestrationRepository orchestrationRepository,
            BuildRepository buildRepository,
            InstanceRepository instanceRepository) {
        this.orchestrationRepository = orchestrationRepository;
        this.buildRepository = buildRepository;
        this.instanceRepository = instanceRepository;

        DockerClient client = null;
        try {
            DefaultDockerClientConfig config = DefaultDockerClientConfig.createDefaultConfigBuilder().build();
            DockerHttpClient httpClient = new ApacheDockerHttpClient.Builder()
                    .dockerHost(config.getDockerHost())
                    .sslConfig(config.getSSLConfig())
                    .maxConnections(100)
                    .connectionTimeout(Duration.ofSeconds(30))
                    .responseTimeout(Duration.ofSeconds(45))
                    .build();
            client = DockerClientImpl.getInstance(config, httpClient);
        } catch (Exception e) {
            log.warn("Failed to initialize DockerClient: {}", e.getMessage());
        }
        this.dockerClient = client;
    }

    @Transactional
    public Map<String, Object> configureOrchestration(
            Integer challengeId, int internalPort, String hostnameBase, String mode, MultipartFile bundleFile, Integer userId) {

        Orchestration orch = orchestrationRepository.findByChallengeId(challengeId)
                .orElse(new Orchestration(challengeId, internalPort, hostnameBase, mode));

        orch.setInternalPort(internalPort);
        orch.setHostnameBase(hostnameBase);
        orch.setMode(mode);
        orch = orchestrationRepository.save(orch);

        String imageName = "chal-" + challengeId;
        String imageTag = "latest";

        if (bundleFile != null && !bundleFile.isEmpty()) {
            buildDockerImage(challengeId, imageName, imageTag, bundleFile);
        }

        Map<String, Object> res = new HashMap<>();
        res.put("status", "configured");
        res.put("challenge_id", challengeId);
        res.put("hostname_base", hostnameBase);
        return res;
    }

    private void buildDockerImage(Integer challengeId, String imageName, String imageTag, MultipartFile bundleFile) {
        if (dockerClient == null) {
            log.warn("DockerClient is null. Saving build record only.");
            buildRepository.save(new Build(challengeId, imageName, imageTag));
            return;
        }

        Path buildDir = null;
        try {
            buildDir = Files.createTempDirectory("chal_build_" + challengeId + "_");
            unzip(bundleFile.getInputStream(), buildDir.toFile());

            File dockerfile = buildDir.resolve("Dockerfile").toFile();
            if (!dockerfile.exists()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bundle does not contain a Dockerfile");
            }

            String fullImageName = imageName + ":" + imageTag;
            dockerClient.buildImageCmd(buildDir.toFile())
                    .withTags(Set.of(fullImageName))
                    .start()
                    .awaitCompletion();

            buildRepository.save(new Build(challengeId, imageName, imageTag));
            log.info("Built Docker image: {}", fullImageName);
        } catch (Exception e) {
            log.error("Failed to build docker image for challenge {}: {}", challengeId, e.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Docker build failed: " + e.getMessage());
        } finally {
            if (buildDir != null) {
                deleteDir(buildDir.toFile());
            }
        }
    }

    @Transactional
    public Map<String, Object> startInstance(Integer challengeId, Integer userId) {
        Orchestration orch = orchestrationRepository.findByChallengeId(challengeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Orchestration config not found"));

        Optional<Instance> existing = instanceRepository.findByChallengeIdAndUserId(challengeId, userId);
        if (existing.isPresent()) {
            Instance inst = existing.get();
            Map<String, Object> res = new HashMap<>();
            res.put("instance_id", inst.getId());
            res.put("hostname_fqdn", inst.getHostnameFqdn());
            return res;
        }

        Build build = buildRepository.findTopByChallengeIdOrderByCreatedAtDesc(challengeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "No build found for challenge"));

        String image = build.getImageName() + ":" + build.getImageTag();
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);
        String hostnameFqdn = orch.getHostnameBase() + "-" + userId + "-" + uniqueId + ".privateer.localhost";
        String containerId = "dummy-container-" + UUID.randomUUID();

        if (dockerClient != null) {
            try {
                String containerName = "chal-" + challengeId + "-user-" + userId + "-" + uniqueId;
                Map<String, String> labels = new HashMap<>();
                labels.put("traefik.enable", "true");
                labels.put("traefik.docker.network", "web");
                labels.put("traefik.http.routers." + containerName + ".rule", "Host(`" + hostnameFqdn + "`)");
                labels.put("traefik.http.routers." + containerName + ".entrypoints", "websecure");
                labels.put("traefik.http.routers." + containerName + ".tls", "true");
                labels.put("traefik.http.services." + containerName + ".loadbalancer.server.port", String.valueOf(orch.getInternalPort()));

                CreateContainerResponse container = dockerClient.createContainerCmd(image)
                        .withName(containerName)
                        .withLabels(labels)
                        .withHostConfig(HostConfig.newHostConfig().withNetworkMode("web"))
                        .exec();

                containerId = container.getId();
                dockerClient.startContainerCmd(containerId).exec();
                log.info("Started container {} for hostname {}", containerId, hostnameFqdn);
            } catch (Exception e) {
                log.error("Failed to start docker container: {}", e.getMessage());
            }
        }

        Instance instance = new Instance(challengeId, userId, containerId, hostnameFqdn);
        instance = instanceRepository.save(instance);

        Map<String, Object> res = new HashMap<>();
        res.put("instance_id", instance.getId());
        res.put("hostname_fqdn", instance.getHostnameFqdn());
        return res;
    }

    @Transactional
    public void stopInstance(Integer instanceId, Integer userId) {
        Instance inst = instanceRepository.findById(instanceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Instance not found"));

        if (dockerClient != null && inst.getContainerId() != null && !inst.getContainerId().startsWith("dummy-")) {
            try {
                dockerClient.stopContainerCmd(inst.getContainerId()).exec();
                dockerClient.removeContainerCmd(inst.getContainerId()).withForce(true).exec();
            } catch (Exception e) {
                log.warn("Failed to stop container {}: {}", inst.getContainerId(), e.getMessage());
            }
        }

        instanceRepository.delete(inst);
    }

    public List<OrchestrationSummaryDTO> getOrchestrationSummary(Integer userId) {
        List<Instance> instances = instanceRepository.findAll();
        List<OrchestrationSummaryDTO> dtos = new ArrayList<>();
        for (Instance inst : instances) {
            if (inst.getUserId().equals(userId)) {
                dtos.add(new OrchestrationSummaryDTO(inst.getChallengeId(), inst.getId(), inst.getHostnameFqdn()));
            }
        }
        return dtos;
    }

    public OrchestrationDashboardDTO getDashboardStats() {
        long activeContainers = instanceRepository.count();
        long activeChallenges = orchestrationRepository.count();
        return new OrchestrationDashboardDTO(activeContainers, activeChallenges);
    }

    @Transactional
    public void deleteOrchestration(Integer challengeId) {
        List<Instance> instances = instanceRepository.findByChallengeId(challengeId);
        for (Instance inst : instances) {
            stopInstance(inst.getId(), inst.getUserId());
        }
        buildRepository.deleteByChallengeId(challengeId);
        orchestrationRepository.deleteByChallengeId(challengeId);
    }

    private void unzip(InputStream is, File targetDir) throws IOException {
        try (ZipInputStream zis = new ZipInputStream(is)) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                File file = new File(targetDir, entry.getName());
                if (entry.isDirectory()) {
                    file.mkdirs();
                } else {
                    file.getParentFile().mkdirs();
                    try (FileOutputStream fos = new FileOutputStream(file)) {
                        byte[] buf = new byte[1024];
                        int len;
                        while ((len = zis.read(buf)) > 0) {
                            fos.write(buf, 0, len);
                        }
                    }
                }
                zis.closeEntry();
            }
        }
    }

    private void deleteDir(File dir) {
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isDirectory()) deleteDir(f);
                else f.delete();
            }
        }
        dir.delete();
    }
}
