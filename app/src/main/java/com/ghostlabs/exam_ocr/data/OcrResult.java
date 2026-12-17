package com.ghostlabs.exam_ocr.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.ghostlabs.exam_ocr.network.OcrResponse;

import java.util.UUID;

@Entity(tableName = "ocr_results")
public class OcrResult {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String submissionId;
    private String imageName;
    private String localImagePath;
    private long createdTimestamp;
    private String exportStatus; // "NOT_EXPORTED", "EXPORTED"
    private boolean isReviewed;

    private String filename;
    private String studentName;
    private String rollNo;
    private String programme;
    private String branchSemester;
    private String catNo;
    private String courseCodeAndName;
    private String date;
    private String pagesUsed;

    private String q1;
    private String q2;
    private String q3;
    private String q4;
    private String q5;
    private String q6;
    private String q7;
    private String q8;
    private String q9;
    private String q10;
    private String partATotal;

    private String q11_i;
    private String q11_ii;
    private String q12_i;
    private String q12_ii;
    private String q13_i;
    private String q13_ii;
    private String q14_i;
    private String q14_ii;
    private String partBTotal;

    private String grandTotal;
    private String rawOcrOutput;

    public OcrResult() {
        this.submissionId = UUID.randomUUID().toString();
        this.createdTimestamp = System.currentTimeMillis();
        this.exportStatus = "NOT_EXPORTED";
        this.isReviewed = false;
    }

    public static OcrResult fromResponse(OcrResponse response, String imageName, String localImagePath) {
        OcrResult result = new OcrResult();
        result.setImageName(imageName);
        result.setLocalImagePath(localImagePath);
        if (response != null) {
            result.setFilename(response.getFilename());
            result.setStudentName(response.getStudentName());
            result.setRollNo(response.getRollNo());
            result.setProgramme(response.getProgramme());
            result.setBranchSemester(response.getBranchSemester());
            result.setCatNo(response.getCatNo());
            result.setCourseCodeAndName(response.getCourseCodeAndName());
            result.setDate(response.getDate());
            result.setPagesUsed(response.getPagesUsed());

            result.setQ1(response.getQ1());
            result.setQ2(response.getQ2());
            result.setQ3(response.getQ3());
            result.setQ4(response.getQ4());
            result.setQ5(response.getQ5());
            result.setQ6(response.getQ6());
            result.setQ7(response.getQ7());
            result.setQ8(response.getQ8());
            result.setQ9(response.getQ9());
            result.setQ10(response.getQ10());
            result.setPartATotal(response.getPartATotal());

            result.setQ11_i(response.getQ11_i());
            result.setQ11_ii(response.getQ11_ii());
            result.setQ12_i(response.getQ12_i());
            result.setQ12_ii(response.getQ12_ii());
            result.setQ13_i(response.getQ13_i());
            result.setQ13_ii(response.getQ13_ii());
            result.setQ14_i(response.getQ14_i());
            result.setQ14_ii(response.getQ14_ii());
            result.setPartBTotal(response.getPartBTotal());

            result.setGrandTotal(response.getGrandTotal());
            result.setRawOcrOutput(response.getRawOcrOutput());
        }
        return result;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getSubmissionId() { return submissionId; }
    public void setSubmissionId(String submissionId) { this.submissionId = submissionId; }

    public String getImageName() { return imageName; }
    public void setImageName(String imageName) { this.imageName = imageName; }

    public String getLocalImagePath() { return localImagePath; }
    public void setLocalImagePath(String localImagePath) { this.localImagePath = localImagePath; }

    public long getCreatedTimestamp() { return createdTimestamp; }
    public void setCreatedTimestamp(long createdTimestamp) { this.createdTimestamp = createdTimestamp; }

    public String getExportStatus() { return exportStatus; }
    public void setExportStatus(String exportStatus) { this.exportStatus = exportStatus; }

    public boolean isReviewed() { return isReviewed; }
    public void setReviewed(boolean reviewed) { isReviewed = reviewed; }

    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getRollNo() { return rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }

    public String getProgramme() { return programme; }
    public void setProgramme(String programme) { this.programme = programme; }

    public String getBranchSemester() { return branchSemester; }
    public void setBranchSemester(String branchSemester) { this.branchSemester = branchSemester; }

    public String getCatNo() { return catNo; }
    public void setCatNo(String catNo) { this.catNo = catNo; }

    public String getCourseCodeAndName() { return courseCodeAndName; }
    public void setCourseCodeAndName(String courseCodeAndName) { this.courseCodeAndName = courseCodeAndName; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getPagesUsed() { return pagesUsed; }
    public void setPagesUsed(String pagesUsed) { this.pagesUsed = pagesUsed; }

    public String getQ1() { return q1; }
    public void setQ1(String q1) { this.q1 = q1; }

    public String getQ2() { return q2; }
    public void setQ2(String q2) { this.q2 = q2; }

    public String getQ3() { return q3; }
    public void setQ3(String q3) { this.q3 = q3; }

    public String getQ4() { return q4; }
    public void setQ4(String q4) { this.q4 = q4; }

    public String getQ5() { return q5; }
    public void setQ5(String q5) { this.q5 = q5; }

    public String getQ6() { return q6; }
    public void setQ6(String q6) { this.q6 = q6; }

    public String getQ7() { return q7; }
    public void setQ7(String q7) { this.q7 = q7; }

    public String getQ8() { return q8; }
    public void setQ8(String q8) { this.q8 = q8; }

    public String getQ9() { return q9; }
    public void setQ9(String q9) { this.q9 = q9; }

    public String getQ10() { return q10; }
    public void setQ10(String q10) { this.q10 = q10; }

    public String getPartATotal() { return partATotal; }
    public void setPartATotal(String partATotal) { this.partATotal = partATotal; }

    public String getQ11_i() { return q11_i; }
    public void setQ11_i(String q11_i) { this.q11_i = q11_i; }

    public String getQ11_ii() { return q11_ii; }
    public void setQ11_ii(String q11_ii) { this.q11_ii = q11_ii; }

    public String getQ12_i() { return q12_i; }
    public void setQ12_i(String q12_i) { this.q12_i = q12_i; }

    public String getQ12_ii() { return q12_ii; }
    public void setQ12_ii(String q12_ii) { this.q12_ii = q12_ii; }

    public String getQ13_i() { return q13_i; }
    public void setQ13_i(String q13_i) { this.q13_i = q13_i; }

    public String getQ13_ii() { return q13_ii; }
    public void setQ13_ii(String q13_ii) { this.q13_ii = q13_ii; }

    public String getQ14_i() { return q14_i; }
    public void setQ14_i(String q14_i) { this.q14_i = q14_i; }

    public String getQ14_ii() { return q14_ii; }
    public void setQ14_ii(String q14_ii) { this.q14_ii = q14_ii; }

    public String getPartBTotal() { return partBTotal; }
    public void setPartBTotal(String partBTotal) { this.partBTotal = partBTotal; }

    public String getGrandTotal() { return grandTotal; }
    public void setGrandTotal(String grandTotal) { this.grandTotal = grandTotal; }

    public String getRawOcrOutput() { return rawOcrOutput; }
    public void setRawOcrOutput(String rawOcrOutput) { this.rawOcrOutput = rawOcrOutput; }
}
