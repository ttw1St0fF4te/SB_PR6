package com.example.pr6.controller.api;

import com.example.pr6.model.Size;
import com.example.pr6.service.SizeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sizes")
@RequiredArgsConstructor
public class SizeRestController {

    private final SizeService sizeService;

    @GetMapping
    public List<Size> getAllSizes() {
        return sizeService.getAllSizes();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Size> getSizeById(@PathVariable Long id) {
        Size size = sizeService.getSizeById(id);
        return size != null ? ResponseEntity.ok(size) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public Size createSize(@RequestBody Size size) {
        return sizeService.saveSize(size);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Size> updateSize(@PathVariable Long id, @RequestBody Size size) {
        Size existing = sizeService.getSizeById(id);
        if (existing == null) return ResponseEntity.notFound().build();
        size.setId(id);
        return ResponseEntity.ok(sizeService.saveSize(size));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSize(@PathVariable Long id) {
        sizeService.deleteSize(id);
        return ResponseEntity.ok().build();
    }
}
