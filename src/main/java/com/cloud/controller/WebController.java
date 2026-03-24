package com.cloud.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@Controller
public class WebController {

    private final Path uploadDir = Paths.get("uploads");
    private final Map<String, String> users = new HashMap<>();

    public WebController() throws IOException {
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }
        users.put("admin", "admin");
    }

    @GetMapping("/")
    public String home(HttpSession session) {
        if (session.getAttribute("user") != null) return "redirect:/files";
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login(HttpSession session) {
        if (session.getAttribute("user") != null) return "redirect:/files";
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session) {

        if (users.containsKey(username) && users.get(username).equals(password)) {
            session.setAttribute("user", username);
            return "redirect:/files";
        }
        return "redirect:/login";
    }

    @PostMapping("/signup")
    public String signup(@RequestParam String username,
                         @RequestParam String password) {
        users.put(username, password);
        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/files")
    public String index(Model model, HttpSession session) throws IOException {

        if (session.getAttribute("user") == null) return "redirect:/login";

        List<String> files = Files.list(uploadDir)
                .map(p -> p.getFileName().toString())
                .toList();

        model.addAttribute("files", files);
        return "index";
    }

    // ✅ MULTI FILE UPLOAD
    @PostMapping("/upload")
    public String upload(@RequestParam("files") MultipartFile[] files,
                         HttpSession session) throws IOException {

        if (session.getAttribute("user") == null) return "redirect:/login";

        for (MultipartFile file : files) {
            if (file.isEmpty()) continue;

            String filename = file.getOriginalFilename().replaceAll("\\s+", "_");
            Path filePath = uploadDir.resolve(filename);

            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        }

        return "redirect:/files";
    }

    @GetMapping("/download/{filename}")
    public ResponseEntity<Resource> download(@PathVariable String filename,
                                             HttpSession session) throws IOException {

        if (session.getAttribute("user") == null)
            return ResponseEntity.status(403).build();

        Path filePath = uploadDir.resolve(filename);
        Resource resource = new UrlResource(filePath.toUri());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(resource);
    }

    @GetMapping("/delete/{filename}")
    public String delete(@PathVariable String filename,
                         HttpSession session) throws IOException {

        if (session.getAttribute("user") == null) return "redirect:/login";

        Files.deleteIfExists(uploadDir.resolve(filename));
        return "redirect:/files";
    }

    @PostMapping("/rename")
    public String renameFile(@RequestParam String oldName,
                             @RequestParam String newName,
                             HttpSession session) throws IOException {

        if (session.getAttribute("user") == null) return "redirect:/login";

        String extension = "";
        int dot = oldName.lastIndexOf(".");
        if (dot != -1) extension = oldName.substring(dot);

        String finalName = newName.replaceAll("\\s+", "_") + extension;

        Path source = uploadDir.resolve(oldName);
        Path target = uploadDir.resolve(finalName);

        Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);

        return "redirect:/files";
    }
}