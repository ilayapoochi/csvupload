package com.example.csvupload;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;

public class CsvMain {
	
	
	
	public static void main(String args[]) {
		String filepath ="D:\\myDownloads\\csvupload1.csv";
		CsvService service = new CsvService();
		try {
			service.importProductsFromCsv(filepath);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

    

   
}

