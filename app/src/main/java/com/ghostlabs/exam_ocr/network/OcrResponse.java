package com.ghostlabs.exam_ocr.network;

import com.google.gson.annotations.SerializedName;

public class OcrResponse {
    @SerializedName("filename")
    private String filename;

    @SerializedName("student_name")
    private String studentName;

    @SerializedName("roll_no")
    private String rollNo;

    @SerializedName("programme")
    private String programme;

    @SerializedName("branch_semester")
    private String branchSemester;

    @SerializedName("cat_no")
    private String catNo;

    @SerializedName("course_code_and_name")
    private String courseCodeAndName;

    @SerializedName("date")
    private String date;

    @SerializedName("pages_used")
    private String pagesUsed;

    @SerializedName("Q1")
    private String q1;

    @SerializedName("Q2")
    private String q2;

    @SerializedName("Q3")
    private String q3;

    @SerializedName("Q4")
    private String q4;

    @SerializedName("Q5")
    private String q5;

    @SerializedName("Q6")
    private String q6;

    @SerializedName("Q7")
    private String q7;

    @SerializedName("Q8")
    private String q8;

    @SerializedName("Q9")
    private String q9;

    @SerializedName("Q10")
    private String q10;

    @SerializedName("part_a_total")
    private String partATotal;

    @SerializedName("Q11_i")
    private String q11_i;

    @SerializedName("Q11_ii")
    private String q11_ii;

    @SerializedName("Q12_i")
    private String q12_i;

    @SerializedName("Q12_ii")
    private String q12_ii;

    @SerializedName("Q13_i")
    private String q13_i;

    @SerializedName("Q13_ii")
    private String q13_ii;

    @SerializedName("Q14_i")
    private String q14_i;

    @SerializedName("Q14_ii")
    private String q14_ii;

    @SerializedName("part_b_total")
    private String partBTotal;

    @SerializedName("grand_total")
    private String grandTotal;

    @SerializedName("raw_ocr_output")
    private String rawOcrOutput;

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
