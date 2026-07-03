package com.drawio.controller;

import com.drawio.dto.DiagramDTO;
import com.drawio.dto.Result;
import com.drawio.service.DiagramService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/diagrams")
@CrossOrigin(origins = "*")
public class DiagramController {

    @Autowired
    private DiagramService diagramService;

    @GetMapping
    public Result<List<DiagramDTO>> getAll() {
        return Result.success(diagramService.findAll());
    }

    @GetMapping("/{id}")
    public Result<DiagramDTO> getById(@PathVariable Long id) {
        DiagramDTO dto = diagramService.findById(id);
        if (dto == null) {
            return Result.error(404, "图表不存在");
        }
        return Result.success(dto);
    }

    @PostMapping
    public Result<DiagramDTO> create(@RequestBody DiagramDTO dto) {
        DiagramDTO created = diagramService.create(dto);
        return Result.success(created);
    }

    @PutMapping("/{id}")
    public Result<DiagramDTO> update(@PathVariable Long id, @RequestBody DiagramDTO dto) {
        DiagramDTO updated = diagramService.update(id, dto);
        if (updated == null) {
            return Result.error(404, "图表不存在");
        }
        return Result.success(updated);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        diagramService.delete(id);
        return Result.success();
    }

    @GetMapping("/search")
    public Result<List<DiagramDTO>> search(@RequestParam String keyword) {
        return Result.success(diagramService.search(keyword));
    }
}
