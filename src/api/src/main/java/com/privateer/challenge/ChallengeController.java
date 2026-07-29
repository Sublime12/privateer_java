package com.privateer.challenge;

import com.privateer.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/challenges")
public class ChallengeController {

    private final ChallengeService challengeService;
    private final ChallengeRepository challengeRepository;
    private final ChallengeFileRepository challengeFileRepository;
    private final SecurityUtils securityUtils;

    public ChallengeController(
            ChallengeService challengeService,
            ChallengeRepository challengeRepository,
            ChallengeFileRepository challengeFileRepository,
            SecurityUtils securityUtils) {
        this.challengeService = challengeService;
        this.challengeRepository = challengeRepository;
        this.challengeFileRepository = challengeFileRepository;
        this.securityUtils = securityUtils;
    }

    @GetMapping({"", "/"})
    public ResponseEntity<List<ChallengeDTO>> listChallenges(
            HttpServletRequest request,
            @RequestParam(name = "include_hidden", defaultValue = "false") boolean includeHidden) {
        boolean consideredAdmin = securityUtils.isConsideredAdmin(request);
        if (includeHidden && !consideredAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only admins may include hidden challenges");
        }
        return ResponseEntity.ok(challengeService.listChallenges(includeHidden, consideredAdmin));
    }

    @PostMapping({"", "/"})
    public ResponseEntity<ChallengeDTO> createChallenge(HttpServletRequest request, @RequestBody ChallengeCreateDTO payload) {
        securityUtils.requireAdmin(request);
        boolean consideredAdmin = securityUtils.isConsideredAdmin(request);
        ChallengeDTO created = challengeService.createChallenge(payload, consideredAdmin);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{cid}")
    public ResponseEntity<ChallengeDTO> getChallenge(HttpServletRequest request, @PathVariable("cid") Integer cid) {
        boolean consideredAdmin = securityUtils.isConsideredAdmin(request);
        return ResponseEntity.ok(challengeService.getChallengeDto(cid, consideredAdmin));
    }

    @PutMapping("/{cid}")
    public ResponseEntity<ChallengeDTO> updateChallenge(
            HttpServletRequest request,
            @PathVariable("cid") Integer cid,
            @RequestBody ChallengeUpdateDTO payload) {
        securityUtils.requireAdmin(request);
        boolean consideredAdmin = securityUtils.isConsideredAdmin(request);
        return ResponseEntity.ok(challengeService.updateChallenge(cid, payload, consideredAdmin));
    }

    @DeleteMapping("/{cid}")
    public ResponseEntity<Void> deleteChallenge(HttpServletRequest request, @PathVariable("cid") Integer cid) {
        securityUtils.requireAdmin(request);
        if (!challengeService.deleteChallenge(cid)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Challenge not found");
        }
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{cid}/visibility")
    public ResponseEntity<ChallengeDTO> setVisibility(
            HttpServletRequest request,
            @PathVariable("cid") Integer cid,
            @RequestParam("visible") boolean visible) {
        securityUtils.requireAdmin(request);
        boolean consideredAdmin = securityUtils.isConsideredAdmin(request);
        ChallengeUpdateDTO update = new ChallengeUpdateDTO();
        update.setVisible(visible);
        return ResponseEntity.ok(challengeService.updateChallenge(cid, update, consideredAdmin));
    }

    @PostMapping("/{cid}/files")
    public ResponseEntity<List<ChallengeFileOutDTO>> uploadFiles(
            HttpServletRequest request,
            @PathVariable("cid") Integer cid,
            @RequestParam("files") List<MultipartFile> files) {
        securityUtils.requireAdmin(request);
        return ResponseEntity.ok(challengeService.uploadFiles(cid, files));
    }

    @GetMapping("/{cid}/files")
    public ResponseEntity<List<ChallengeFileOutDTO>> listFiles(HttpServletRequest request, @PathVariable("cid") Integer cid) {
        boolean consideredAdmin = securityUtils.isConsideredAdmin(request);
        challengeService.getChallengeDto(cid, consideredAdmin); // validates visibility
        return ResponseEntity.ok(challengeService.listFiles(cid));
    }

    @GetMapping("/files/{fid}")
    public ResponseEntity<Resource> downloadFile(HttpServletRequest request, @PathVariable("fid") Integer fid) {
        boolean consideredAdmin = securityUtils.isConsideredAdmin(request);

        ChallengeFile cf = challengeFileRepository.findById(fid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "File not found"));

        Challenge chal = cf.getChallenge();
        if (chal != null && !chal.getVisible() && !consideredAdmin) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "File not found");
        }

        Path path = challengeService.getUploadDir().resolve(cf.getFilename());
        if (!path.toFile().exists()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "File missing on server");
        }

        Resource resource = new FileSystemResource(path.toFile());
        String contentType = cf.getContentType() != null ? cf.getContentType() : MediaType.APPLICATION_OCTET_STREAM_VALUE;

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + cf.getOriginalName() + "\"")
                .body(resource);
    }

    @DeleteMapping("/files/{fid}")
    public ResponseEntity<Void> deleteFile(HttpServletRequest request, @PathVariable("fid") Integer fid) {
        securityUtils.requireAdmin(request);
        if (!challengeService.deleteFile(fid)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "File not found");
        }
        return ResponseEntity.noContent().build();
    }
}
