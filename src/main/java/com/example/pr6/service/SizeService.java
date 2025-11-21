package com.example.pr6.service;

import com.example.pr6.model.Size;
import com.example.pr6.repository.SizeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SizeService {
    private final SizeRepository sizeRepository;

    public List<Size> getAllSizes() { return sizeRepository.findAll(); }
    public Size getSizeById(Long id) { return sizeRepository.findById(id).orElse(null); }
    public Size saveSize(Size size) { return sizeRepository.save(size); }
    public void deleteSize(Long id) { sizeRepository.deleteById(id); }
}
