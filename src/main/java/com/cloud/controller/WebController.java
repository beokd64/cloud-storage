package com.cloud.controller;

import org.springframework.core.io.*;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@Controller
@SessionAttributes("user")
public class WebController {

    private final String UPLOAD_DIR = "uploads";
    private Map<String, String> users = new HashMap<>();

    public WebController() throws IOException {
        Files.createDirectories(Paths.get(UPLOAD_DIR));
    }

    @ModelAttribute("user")
    public String user() {
        return null;
    }

    // ================= LOGIN PAGE =================
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // ================= LOGIN =================
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        Model model) {

        if(users.containsKey(username) && users.get(username).equals(password)) {
            model.addAttribute("user", username);
            return "redirect:/";
        }

        return "login";
    }

    // ================= SIGN UP =================
    @PostMapping("/signup")
    public String signup(@RequestParam String username,
                         @RequestParam String password) {

        if(!users.containsKey(username)) {
            users.put(username, password);
        }

        return "login";
    }

    // ================= HOME =================
    @GetMapping("/")
    public String home(Model model, @ModelAttribute("user") String user) throws IOException {
        if(user == null) return "redirect:/login";

        List<String> files = new ArrayList<>();
        DirectoryStream<Path> stream = Files.newDirectoryStream(Paths.get(UPLOAD_DIR));
        for (Path path : stream) {
            files.add(path.getFileName().toString());
        }

        model.addAttribute("files", files);
        return "index";
    }

    // ================= UPLOAD =================
    @PostMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile file) throws IOException {
        Path path = Paths.get(UPLOAD_DIR, file.getOriginalFilename());
        Files.write(path, file.getBytes());
        return "redirect:/";
    }

    // ================= DOWNLOAD =================
    @GetMapping("/download/{filename}")
    public ResponseEntity<Resource> download(@PathVariable String filename) throws IOException {
        Path path = Paths.get(UPLOAD_DIR).resolve(filename);
        Resource resource = new UrlResource(path.toUri());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .header(HttpHeaders.CONTENT_TYPE, Files.probeContentType(path))
                .body(resource);
    }

    // ================= DELETE =================
    @GetMapping("/delete/{filename}")
    public String delete(@PathVariable String filename) throws IOException {
        Files.deleteIfExists(Paths.get(UPLOAD_DIR).resolve(filename));
        return "redirect:/";
    }
}