package com.kyc.e_kyc.Dao;

import com.kyc.e_kyc.Entity.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class DocumentDao {

    @Autowired
    private JdbcTemplate jdbc;

    // INSERT (save metadata)
    public int save(Document doc) {
        String sql = """
            INSERT INTO documents 
            (user_id, doc_type, file_path, file_name, file_size, encrypted) 
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        return jdbc.update(sql,
                doc.getUserId(),
                doc.getDocType(),
                doc.getFilePath(),
                doc.getFileName(),
                doc.getFileSize(),
                doc.isEncrypted()
        );
    }

    // GET BY DOC ID
    public Document findById(Long docId) {
        try {
            return jdbc.queryForObject(
                    "SELECT * FROM documents WHERE doc_id = ?",
                    new Object[]{docId},
                    (rs, rowNum) -> {
                        Document d = new Document();
                        d.setDocId(rs.getLong("doc_id"));
                        d.setUserId(rs.getLong("user_id"));
                        d.setDocType(rs.getString("doc_type"));
                        d.setFilePath(rs.getString("file_path"));
                        d.setFileName(rs.getString("file_name"));
                        d.setFileSize(rs.getLong("file_size"));
                        d.setEncrypted(rs.getBoolean("encrypted"));
                        d.setUploadDate(rs.getString("upload_date"));
                        return d;
                    }
            );
        } catch (Exception e) {
            return null;
        }
    }

    // GET LIST BY USER ID
    public List<Document> findByUserId(Long userId) {
        return jdbc.query(
                "SELECT * FROM documents WHERE user_id = ?",
                new Object[]{userId},
                (rs, rowNum) -> {
                    Document d = new Document();
                    d.setDocId(rs.getLong("doc_id"));
                    d.setUserId(rs.getLong("user_id"));
                    d.setDocType(rs.getString("doc_type"));
                    d.setFilePath(rs.getString("file_path"));
                    d.setFileName(rs.getString("file_name"));
                    d.setFileSize(rs.getLong("file_size"));
                    d.setEncrypted(rs.getBoolean("encrypted"));
                    d.setUploadDate(rs.getString("upload_date"));
                    return d;
                }
        );
    }

    // UPDATE encrypted flag
    public int updateEncryptionFlag(Long docId, boolean encrypted) {
        return jdbc.update(
                "UPDATE documents SET encrypted = ? WHERE doc_id = ?",
                encrypted, docId
        );
    }

    // DELETE BY ID
    public int delete(Long docId) {
        return jdbc.update("DELETE FROM documents WHERE doc_id = ?", docId);
    }
}
