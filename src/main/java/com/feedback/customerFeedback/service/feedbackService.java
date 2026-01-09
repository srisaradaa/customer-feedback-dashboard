package com.feedback.customerFeedback.service;

import com.feedback.customerFeedback.model.feedback;
import com.feedback.customerFeedback.repository.feedbackRepository;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class feedbackService {
    private final feedbackRepository repository;

    public feedbackService(feedbackRepository repository){
        this.repository=repository;
    }

    @Transactional
    public feedback saveFeedback(feedback fb){
        if (fb.getRating()<1 || fb.getRating()>5){
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }
        if (fb.getCustomerName()==null || fb.getCustomerName().trim().isEmpty()){
            throw new IllegalArgumentException("Name cannot be blank");
        }
        if (fb.getSubmittedAt()==null){
            fb.setSubmittedAt(LocalDateTime.now());
        }
        return repository.save(fb);
    }

    public List<feedback> getAllFeedback(){
        return repository.findAll();
    }

    public Map<String, Object> getSummary(){
        List<feedback> all=repository.findAll();
        double avgRating=all.stream().mapToInt(f->f.getRating()).average().orElse(0.0);
        Map<String, Object> summary=new HashMap<>();
        summary.put("totalFeedbacks",all.size());
        summary.put("averageRating",avgRating);
        return summary;
    }

    public ByteArrayInputStream exportToCSV(){
        List<feedback> feedbacks=getAllFeedback();
        StringBuilder sb=new StringBuilder();
        sb.append("ID,Customer Name,Comments,Rating\n");
        for (feedback f:feedbacks){
            sb.append(f.getId()).append(",");
            sb.append(f.getCustomerName()).append(",");
            sb.append(f.getComments()).append(",");
            sb.append(f.getRating()).append("\n");
        }
        return new ByteArrayInputStream(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    public ByteArrayInputStream exportToPDF(){
        List<feedback> feedbacks=getAllFeedback();
        Document document=new Document();
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        try{
            PdfPTable table=new PdfPTable(4);
            table.addCell("ID");
            table.addCell("Customer Name");
            table.addCell("Comments");
            table.addCell("Ratings");
            for (feedback f:feedbacks) {
                table.addCell(String.valueOf(f.getId()));
                table.addCell(f.getCustomerName());
                table.addCell(f.getComments());
                table.addCell(String.valueOf(f.getRating()));
            }
            PdfWriter.getInstance(document, out);
            document.open();
            document.add(new Paragraph("Customer Feedback Summary"));
            document.add(table);
            document.close();
        }
        catch (Exception e){
            e.printStackTrace();
        }
        return new ByteArrayInputStream(out.toByteArray());
    }
}