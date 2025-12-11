package com.example.Admin.service;

import com.example.Admin.model.HangHoa;
import com.example.Admin.repository.HangHoaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class HangHoaService {
    @Autowired
    private HangHoaRepository hangHoaRepository;

    public List<HangHoa> findAll() {
        return hangHoaRepository.findAll();
    }

    public HangHoa findById(int id) {
        return hangHoaRepository.findById(id).orElse(null);
    }

    public HangHoa save(HangHoa hangHoa) {
        return hangHoaRepository.save(hangHoa);
    }

    public void deleteById(int id) {
        hangHoaRepository.deleteById(id);
    }

    public List<HangHoa> saveAll(List<HangHoa> hangHoas) {
        return hangHoaRepository.saveAll(hangHoas);
    }
}
