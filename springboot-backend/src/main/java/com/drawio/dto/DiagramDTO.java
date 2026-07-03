package com.drawio.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DiagramDTO {

    private Long id;
    private String name;
    private String content;
    private String shapes;
    private Long size;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public static DiagramDTO fromEntity(com.drawio.entity.Diagram diagram) {
        DiagramDTO dto = new DiagramDTO();
        dto.setId(diagram.getId());
        dto.setName(diagram.getName());
        dto.setContent(diagram.getContent());
        dto.setShapes(diagram.getShapes());
        dto.setSize(diagram.getSize());
        dto.setCreateTime(diagram.getCreateTime());
        dto.setUpdateTime(diagram.getUpdateTime());
        return dto;
    }
}
