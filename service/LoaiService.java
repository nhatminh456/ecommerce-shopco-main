package com.example.Admin.service;

import com.example.Admin.model.Loai;
import com.example.Admin.repository.LoaiRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class LoaiService {
    @Autowired
    private LoaiRepository loaiRepository;

    public List<Loai> findAll() {
        return loaiRepository.findAll();
    }
}
