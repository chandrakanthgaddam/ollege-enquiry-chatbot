package com.college.chatbot.config;

import com.college.chatbot.model.CollegeFaq;
import com.college.chatbot.repository.CollegeFaqRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final CollegeFaqRepository faqRepository;

    public DataSeeder(CollegeFaqRepository faqRepository) {
        this.faqRepository = faqRepository;
    }

    @Override
    public void run(String... args) {
        if (faqRepository.count() > 0) {
            return;
        }

        List<CollegeFaq> initialFaqs = List.of(
                new CollegeFaq(
                        "Admissions",
                        "How can I apply for undergraduate and postgraduate admissions?",
                        "Applications are open online through the AITS Admissions Portal. Candidates must register, upload academic transcripts, select up to 3 preferred programs, and pay the ₹1,000 application fee. Shortlisted applicants are invited for counseling or entrance verification.",
                        "apply, admission, application, portal, registration, dates, deadline"
                ),
                new CollegeFaq(
                        "Admissions",
                        "What are the eligibility criteria for B.Tech Computer Science?",
                        "Applicants must have passed 10+2 (or equivalent) with Physics, Chemistry, and Mathematics with at least 60% aggregate marks, along with a valid JEE Main, state CET, or AITS Entrance Test (AITSET) score.",
                        "eligibility, btech, cse, computer science, marks, jee, cet, entrance"
                ),
                new CollegeFaq(
                        "Courses & Fees",
                        "What courses are offered and what is the annual tuition fee structure?",
                        "AITS offers B.Tech (CSE, AI & Data Science, ECE, Mechanical, Civil) at ₹1,45,000/year; BCA & B.Sc. Computer Science at ₹85,000/year; MBA at ₹1,65,000/year; and M.Tech at ₹1,20,000/year. Exam and lab fees are included.",
                        "courses, programs, fees, tuition, btech, mba, bca, mtech, cost, structure"
                ),
                new CollegeFaq(
                        "Scholarships",
                        "Are merit scholarships or financial aid available?",
                        "Yes! Merit scholarships up to 75% tuition waiver are awarded to students scoring 90%+ in 10+2 or top 5% in JEE/AITSET. Need-based financial aid, sibling concessions (15%), and government post-matric scholarships are also supported.",
                        "scholarship, waiver, financial aid, discount, merit, concession"
                ),
                new CollegeFaq(
                        "Placements",
                        "How are the campus placements and top recruiters?",
                        "AITS recorded a 94% placement rate in the latest cycle with 180+ recruiters including TCS, Infosys, Accenture, Amazon, Deloitte, and Bosch. The highest package reached ₹28 LPA and the average package stands at ₹7.4 LPA.",
                        "placement, jobs, salary, package, recruiters, companies, internship, career"
                ),
                new CollegeFaq(
                        "Hostel & Campus",
                        "Are hostel, mess, and transport facilities available?",
                        "Separate AC and Non-AC hostels for boys and girls are available inside the 45-acre green campus with 24/7 Wi-Fi, biometric security, laundry, gym, and hygienic vegetarian/non-vegetarian dining (₹78,000–₹1,05,000/year). College buses cover 22 city routes.",
                        "hostel, accommodation, mess, food, wifi, bus, transport, campus, library"
                ),
                new CollegeFaq(
                        "Documents & Counseling",
                        "What documents are required during admission counseling?",
                        "Bring original and 2 self-attested copies of: 10th & 12th marksheets, Transfer/Migration Certificate, Entrance Exam Scorecard, Government ID (Aadhaar/Passport), 4 passport-size photos, and Category/Income certificate if applicable.",
                        "documents, certificates, counseling, verification, marksheet, id"
                ),
                new CollegeFaq(
                        "Contact & Timings",
                        "What are the college office hours and admission helpline details?",
                        "The Admissions Office is open Monday to Saturday from 9:00 AM to 5:30 PM. You can reach the helpline at +91-80-2345-6789, email admissions@aits.edu.in, or submit a callback request using the 'Submit Enquiry' button.",
                        "contact, phone, email, helpline, address, timings, hours, office"
                )
        );

        faqRepository.saveAll(initialFaqs);
    }
}
