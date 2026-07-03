package com.drawio.service;

import com.drawio.dto.DiagramDTO;
import com.drawio.entity.Diagram;
import com.drawio.repository.DiagramRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class DiagramService {

    @Autowired
    private DiagramRepository diagramRepository;

    public List<DiagramDTO> findAll() {
        return diagramRepository.findAll().stream()
                .map(DiagramDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public DiagramDTO findById(Long id) {
        return diagramRepository.findById(id)
                .map(DiagramDTO::fromEntity)
                .orElse(null);
    }

    public DiagramDTO create(DiagramDTO dto) {
        Diagram diagram = new Diagram();
        diagram.setName(dto.getName());
        diagram.setContent(dto.getContent());
        diagram.setShapes(dto.getShapes());
        diagram.setSize(dto.getSize());
        Diagram saved = diagramRepository.save(diagram);
        return DiagramDTO.fromEntity(saved);
    }

    public DiagramDTO update(Long id, DiagramDTO dto) {
        return diagramRepository.findById(id)
                .map(diagram -> {
                    diagram.setName(dto.getName());
                    diagram.setContent(dto.getContent());
                    diagram.setShapes(dto.getShapes());
                    diagram.setSize(dto.getSize());
                    Diagram updated = diagramRepository.save(diagram);
                    return DiagramDTO.fromEntity(updated);
                })
                .orElse(null);
    }

    public void delete(Long id) {
        diagramRepository.deleteById(id);
    }

    public List<DiagramDTO> search(String keyword) {
        return diagramRepository.search(keyword).stream()
                .map(DiagramDTO::fromEntity)
                .collect(Collectors.toList());
    }
}
