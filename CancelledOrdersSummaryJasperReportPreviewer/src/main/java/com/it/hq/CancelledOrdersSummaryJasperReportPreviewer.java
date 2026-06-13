package com.it.hq;

import java.sql.Connection;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import com.federalhq.common.connectionmanager.oracle.dbconn.Database;
import com.federalhq.common.connectionmanager.oracle.dbconn.DatabaseConfig;
import com.federalhq.common.connectionmanager.oracle.dbconn.DatabaseConfigManager;

import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;

public class CancelledOrdersSummaryJasperReportPreviewer {

    public static void main(String[] args) {
    	
    	System.out.println(
    		    "User: "
    		    + System.getProperty("user.name")
    		);

        if (args.length < 4) {
            System.out.println("Usage: Wrong number of parameters>");
            return;
        }

        try {
            initializeDB();

            String sret_from_date = args[0];
            String sret_to_date = args[1];
            String custCd = args[2];
            String custBr = args[3];
            
            for (int i = 0; i < args.length; i++) {
                System.out.println("args[" + i + "] = " + args[i]);
            }

            try(Connection conn = Database.getInstance().getConnection("HQ")) {


            	LocalDate from_date =
            	        LocalDate.parse(
            	        		sret_from_date,
            	            DateTimeFormatter.ofPattern("yyyy-MM-dd")
            	        );
            	LocalDate to_date =
            	        LocalDate.parse(
            	        		sret_to_date,
            	            DateTimeFormatter.ofPattern("yyyy-MM-dd")
            	        );

            	
            	
            	
            	PrintCancelledDAO dao =
            	        new PrintCancelledDAO();

            	boolean saved = dao.insertPrintRecord(
            	        from_date,
            	        to_date,
            	        custCd,
            	        custBr,
            	        conn
            	);
            	
            	System.out.println("Saved: " + saved);
            	
            	Map<String, Object> params = new HashMap<>();
                params.put("PRINT_FROM_DATE", java.sql.Date.valueOf(sret_from_date)); 
                params.put("PRINT_TO_DATE", java.sql.Date.valueOf(sret_to_date)); 
                params.put("CUST_CD", custCd); 
                params.put("CUST_BR", custBr); 
                // IMPORTANT: use yyyy-MM-dd format

                String reportPath = "\\\\win2012-server\\share\\programs\\jasper_reports\\CancelledOrdersSummaryReport.jasper";

                JasperPrint print = JasperFillManager.fillReport(
                        reportPath,
                        params,
                        conn
                );

                // 🔥 THIS IS THE PREVIEW
                System.out.println("Before viewer");

                JasperViewer viewer = new JasperViewer(print, false);
                viewer.setTitle("Receiving: Cancelled Orders Preview");
                viewer.setVisible(true);

                System.out.println("After viewer");
                
            }

            
           

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void initializeDB() {
        try {
            DatabaseConfig dbConfig = new DatabaseConfig();
//            dbConfig.setXmlConfigFilename("C:\\batchfiles\\config\\timmy.xml");
            dbConfig.setXmlConfigFilename("c:\\batchfiles\\config\\dbconfig_hq.xml");
            dbConfig.loadConfiguration();

            DatabaseConfigManager.getInstance().add(dbConfig);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}