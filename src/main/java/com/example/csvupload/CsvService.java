package com.example.csvupload;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.transaction.Transactional;

@Service
public class CsvService {

    @Autowired
    private InventoryRepository invRepository;
    
    private static final Logger logger = LoggerFactory.getLogger(CsvService.class);

    @Transactional
    public void saveUsersFromCsv(MultipartFile file) throws IOException {
        List<Inventory> batch = new ArrayList<>();
        int batchSize = 1000; // adjust for performance

        try (BufferedReader br = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] fields = line.split(",");

                Inventory inv = new Inventory();
                
                inv.setCategory(fields[1]);
                inv.setSubCategory(fields[2]);
                inv.setmDate(new Date());
                inv.setExpiryDate(new Date());
                inv.setSpecification(fields[3]);
                inv.setPrice(new BigDecimal(fields[4]));
                inv.setStock(fields[5]);
                inv.setModel(fields[6]);
                inv.setSeller(fields[7]);
                inv.setLocation(fields[8]);
            	
            	batch.add(inv);

                if (batch.size() >= batchSize) {
                	invRepository.saveAll(batch);
                    batch.clear();
                }
            }
            if (!batch.isEmpty()) {
            	invRepository.saveAll(batch);
            }
        }
    }
    
    

    @Transactional // Ensures all operations are part of a single transaction
    public void importProductsFromCsv(String filePath) throws IOException {
    	logger.info("fullPath - {}",filePath);
        Path path = Paths.get(filePath);

        // Use try-with-resources to ensure the stream and underlying file handle are closed
        try (BufferedReader lines = Files.newBufferedReader(path)) {
        	
            List<Inventory> invs = lines.lines()
                .skip(1) // Skip the header line if present
                .map( str -> this.mapCsvLineToProduct(str)) // Map each line to a Product object
                .collect(Collectors.toList()); // Collect into a List for bulk save
            logger.info("list size - {}",invs.size());
            // Save all entities to the database using the JPA repository
            invRepository.saveAll(invs);

        } catch (IOException e) {
            // Handle file reading exceptions
            e.printStackTrace();
            throw e;
        }
    }
    
    private Inventory mapCsvLineToProduct(String line) {
        // Basic CSV parsing using String.split(), consider OpenCSV for more complex CSVs
        String[] fields = line.split(",");
        logger.info("create Inventory.. ");
        if (fields.length != 9) {
            throw new IllegalArgumentException("Invalid CSV line format: " + line);
        }
        
        Inventory inv = new Inventory();
        inv.setName(fields[0]);
        
        inv.setCategory(fields[1]);
        inv.setSubCategory(fields[2]);
        inv.setmDate(new Date());
        inv.setExpiryDate(new Date());
        inv.setSpecification(fields[3]);
        inv.setPrice(new BigDecimal(fields[4]));
        inv.setStock(fields[5]);
        inv.setModel(fields[6]);
        inv.setSeller(fields[7]);
        inv.setLocation(fields[8]);
        return inv;
    }
}
