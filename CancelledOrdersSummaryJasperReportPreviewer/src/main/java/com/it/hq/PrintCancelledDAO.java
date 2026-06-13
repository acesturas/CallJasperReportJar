package com.it.hq;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class PrintCancelledDAO {
	
	public boolean insertPrintRecord(LocalDate sretFromDate, LocalDate sretToDate, String custCd, String custBr, Connection conn) {

		Date sqlSretFromDate = java.sql.Date.valueOf(sretFromDate);
		Date sqlSretToDate = java.sql.Date.valueOf(sretToDate);

	    String generatedRefNo = null;
	
	    String sqlSelect = """
	              SELECT srd.rtv_no AS srd_rtv_no,
					        MAX(c.cust_name) OVER (PARTITION BY srd.rtv_no) AS cust_name,
					        MAX(cb.branch_name) OVER (PARTITION BY srd.rtv_no) AS branch_name ,
					       stgd.tracking_no,
					       p.prod_name,
					       srd.qty AS srd_qty,
					       srd.item_no AS srd_item_no,
					       sd.sret_no,
						   MAX(sh.created_by) OVER (PARTITION BY srd.rtv_no) AS created_by,
						   MAX(sh.sret_date) OVER (PARTITION BY srd.rtv_no) AS sret_date
					FROM sret_rtv_dt srd,
					     sret_dt sd,
					     sret_hd sh,
					     s_order_cnclld_ordrs_stg_dt stgd,
					     customer c,
					     customer_branch cb,
					     product p
					WHERE srd.rtv_no = sd.rtv_no(+)
					  AND srd.item_no = sd.rtv_item_no(+)
					  AND sd.sret_no = sh.sret_no(+)
					  AND stgd.rtv_no(+) = srd.rtv_no
					  AND c.cust_cd(+) = sh.cust_cd
					  AND cb.cust_cd(+) = sh.cust_cd
					  AND cb.cust_br(+) = sh.cust_br
					  AND p.prod_cd = srd.prod_cd
					  AND srd.rtv_no IN (
					    SELECT sd.rtv_no
					    FROM sret_dt sd,
					         sret_hd sh
					    WHERE sh.sret_no = sd.sret_no
						 	 AND TRUNC(sh.sret_date)
					BETWEEN TRUNC(?)
					    	 AND TRUNC(?)
						     AND sh.cust_cd =  ?
							 AND sh.cust_br = ?
					)
					ORDER BY srd.rtv_no, srd.item_no
	            """;
	
	    String sqlInsertPrint = """
	            INSERT INTO PRINTED_RETURNS
	            (
	                print_ref,
	                param_from_date,
	                param_to_date,
	                param_cust_cd,
	                param_cust_br,
	                pdf_file,
	                printed_by,
	                printed_on
	            )
	            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
	            """;
	
	
	    try {
	
	        conn.setAutoCommit(false);
	
	        try (PreparedStatement ps1 = conn.prepareStatement(sqlSelect)) {
	        	
	            ps1.setDate(1, sqlSretFromDate);
	            ps1.setDate(2, sqlSretToDate);
	            ps1.setString(3, custCd);
	            ps1.setString(4, custBr);
	
	            try (ResultSet rs1 = ps1.executeQuery()) {
	
	                if (!rs1.next()) {
	                    return false;
	                }
	
	                generatedRefNo = generateRefNo(conn);
	
	                // Insert Header
	                try (PreparedStatement ps2 = conn.prepareStatement(sqlInsertPrint)) {
	                	ps2.setString(1, generatedRefNo);
	                	ps2.setDate(2, sqlSretFromDate);
	                	ps2.setDate(3, sqlSretToDate);
	                	ps2.setString(4, custCd);
	                	ps2.setString(5, custBr);
	                	ps2.setString(6, "not yet implemented");
	                	ps2.setString(7, rs1.getString("created_by"));
	                	ps2.setTimestamp(8, new java.sql.Timestamp(System.currentTimeMillis()));
	                    ps2.executeUpdate();
	                }
	
	                conn.commit();
	                return true;
	            }
	        }
	        
	        
	
	    } catch (Exception e) {
	
	        try {
	            conn.rollback();
	        } catch (SQLException ex) {
	            ex.printStackTrace();
	        }
	
	        e.printStackTrace();
	    }
	
	    return false;
	}
	

	public String generateRefNo(Connection conn) throws SQLException {
		
		System.out.println("In PrintCancelledDAO generateRefNo");

        String sql = "SELECT GET_NEXT_REF_NO_BU(?, ?, ?, ?, ?) FROM dual";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "PRINTED_RETURNS");
            ps.setString(2, "PRINT_REF");
            ps.setString(3, "YYYYMMDD");
            ps.setString(4, "PR");
            ps.setString(5, "HQ");

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(1);
                }
            }
        }

        return null;
    }
	

}
