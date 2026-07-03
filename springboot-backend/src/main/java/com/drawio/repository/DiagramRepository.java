package com.drawio.repository;

import com.drawio.entity.Diagram;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiagramRepository extends JpaRepository<Diagram, Long> {

    @Query("SELECT d FROM Diagram d WHERE d.name LIKE %:keyword% OR d.shapes LIKE %:keyword%")
    List<Diagram> search(@Param("keyword") String keyword);
}
