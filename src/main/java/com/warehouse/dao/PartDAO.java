package com.warehouse.dao;

import com.warehouse.model.Part;
import java.util.List;

public interface PartDAO {
    void addPart(Part part);
    Part getPart(int id);
    List<Part> getAllParts();
    List<Part> searchPartsByName(String name);
    void updatePart(Part part);
    void deletePart(int id);
    boolean updateQuantity(int id, int quantity);
}