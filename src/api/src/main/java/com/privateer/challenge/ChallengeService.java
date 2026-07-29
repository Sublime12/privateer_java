package com.privateer.challenge;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ChallengeService {

    private final ChallengeRepository challengeRepository;
    private final ChallengeFileRepository challengeFileRepository;

    @Value("${privateer.uploads-dir:uploads}")
    private String uploadsDirStr;

    public ChallengeService(ChallengeRepository challengeRepository, ChallengeFileRepository challengeFileRepository) {
        this.challengeRepository = challengeRepository;
        this.challengeFileRepository = challengeFileRepository;
    }

    public Path getUploadDir() {
        Path p = Paths.get(uploadsDirStr);
        if (!Files.exists(p)) {
            try {
                Files.createDirectories(p);
            } catch (IOException e) {
                throw new RuntimeException("Could not create upload directory", e);
            }
        }
        return p;
    }

    public List<ChallengeDTO> listChallenges(boolean includeHidden, boolean includeFlag) {
        List<Challenge> challenges = includeHidden ? challengeRepository.findAll() : challengeRepository.findByVisibleTrue();
        return challenges.stream().map(c -> new ChallengeDTO(c, includeFlag)).toList();
    }

    public Challenge getChallengeOrThrow(Integer id) {
        return challengeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Challenge not found"));
    }

    public ChallengeDTO getChallengeDto(Integer id, boolean includeFlag) {
        Challenge c = getChallengeOrThrow(id);
        if (!c.getVisible() && !includeFlag) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Challenge not found");
        }
        return new ChallengeDTO(c, includeFlag);
    }

    @Transactional
    public ChallengeDTO createChallenge(ChallengeCreateDTO dto, boolean includeFlag) {
        Challenge c = new Challenge();
        c.setName(dto.getName());
        c.setDescription(dto.getDescription());
        if (dto.getVisible() != null) c.setVisible(dto.getVisible());
        if (dto.getTags() != null) c.setTags(dto.getTags());
        if (dto.getFlag() != null) c.setFlag(dto.getFlag());
        if (dto.getPoints() != null) c.setPoints(dto.getPoints());
        if (dto.getMaxSubmissions() != null) c.setMaxSubmissions(dto.getMaxSubmissions());

        c = challengeRepository.save(c);
        return new ChallengeDTO(c, includeFlag);
    }

    @Transactional
    public ChallengeDTO updateChallenge(Integer id, ChallengeUpdateDTO dto, boolean includeFlag) {
        Challenge c = getChallengeOrThrow(id);

        if (dto.getName() != null) c.setName(dto.getName());
        if (dto.getDescription() != null) c.setDescription(dto.getDescription());
        if (dto.getVisible() != null) c.setVisible(dto.getVisible());
        if (dto.getTags() != null) c.setTags(dto.getTags());
        if (dto.getFlag() != null) c.setFlag(dto.getFlag());
        if (dto.getPoints() != null) c.setPoints(dto.getPoints());
        if (dto.getMaxSubmissions() != null) c.setMaxSubmissions(dto.getMaxSubmissions());

        c = challengeRepository.save(c);
        return new ChallengeDTO(c, includeFlag);
    }

    @Transactional
    public boolean deleteChallenge(Integer id) {
        if (!challengeRepository.existsById(id)) return false;
        challengeRepository.deleteById(id);
        return true;
    }

    @Transactional
    public List<ChallengeFileOutDTO> uploadFiles(Integer challengeId, List<MultipartFile> files) {
        Challenge challenge = getChallengeOrThrow(challengeId);
        Path uploadDir = getUploadDir();
        List<ChallengeFileOutDTO> result = new ArrayList<>();

        for (MultipartFile file : files) {
            if (file.isEmpty()) continue;
            String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "file";
            String savedName = UUID.randomUUID() + "_" + originalName;
            Path target = uploadDir.resolve(savedName);

            try {
                file.transferTo(target.toFile());
            } catch (IOException e) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to store file: " + originalName);
            }

            ChallengeFile cf = new ChallengeFile(challenge, savedName, originalName, file.getContentType());
            cf = challengeFileRepository.save(cf);
            result.add(new ChallengeFileOutDTO(cf));
        }

        return result;
    }

    public List<ChallengeFileOutDTO> listFiles(Integer challengeId) {
        return challengeFileRepository.findByChallengeId(challengeId)
                .stream().map(ChallengeFileOutDTO::new).toList();
    }

    @Transactional
    public boolean deleteFile(Integer fileId) {
        ChallengeFile cf = challengeFileRepository.findById(fileId).orElse(null);
        if (cf == null) return false;

        Path path = getUploadDir().resolve(cf.getFilename());
        File file = path.toFile();
        if (file.exists()) {
            file.delete();
        }

        challengeFileRepository.delete(cf);
        return true;
    }
}
