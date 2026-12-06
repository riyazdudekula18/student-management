package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@Controller
public class StudentController {

    @Autowired
    private StudentRepository repo;

    @GetMapping("/students")
    public String listStudents(Model model) {
        model.addAttribute("students", repo.findAll());
        model.addAttribute("student", new Student());
        model.addAttribute("activeTab", "students");
        return "students";
    }

    @PostMapping("/students/save")
    public String saveStudent(@ModelAttribute("student") Student student) {
        repo.save(student);
        return "redirect:/students";
    }

    @GetMapping("/students/edit/{id}")
    public String editStudent(@PathVariable int id, Model model) {
        Student student = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid student Id:" + id));
        model.addAttribute("student", student);
        model.addAttribute("students", repo.findAll());
        model.addAttribute("activeTab", "students");
        return "students";
    }

    @GetMapping("/students/delete/{id}")
    public String deleteStudent(@PathVariable int id) {
        repo.deleteById(id);
        return "redirect:/students";
    }

    @GetMapping("/seating")
    public String generateSeating(@RequestParam(defaultValue = "1") int year,
                                  Model model) {
        List<Student> yearStudents = repo.findByYear(year);

        // 1. Branch-wise ga students ni group cheyadam
        java.util.Map<String, List<Student>> branchMap = new java.util.HashMap<>();
        for (Student s : yearStudents) {
            String br = (s.getBranch() != null) ? s.getBranch().trim().toUpperCase() : "OTHER";
            branchMap.computeIfAbsent(br, k -> new ArrayList<>()).add(s);
        }

        // 2. Ekkuva students unna branches mundu vachela PriorityQueue
        java.util.PriorityQueue<List<Student>> pq = new java.util.PriorityQueue<>(
            (a, b) -> Integer.compare(b.size(), a.size())
        );
        pq.addAll(branchMap.values());

        // 3. Different branches ni pair chesi benches (2 per bench) tayaru cheyadam
        List<List<Student>> allBenches = new ArrayList<>();
        while (!pq.isEmpty()) {
            List<Student> firstBranch = pq.poll();
            Student s1 = firstBranch.remove(0);

            List<Student> bench = new ArrayList<>();
            bench.add(s1);

            if (!pq.isEmpty()) {
                List<Student> secondBranch = pq.poll();
                Student s2 = secondBranch.remove(0);
                bench.add(s2);

                if (!secondBranch.isEmpty()) {
                    pq.add(secondBranch);
                }
            }
            if (!firstBranch.isEmpty()) {
                pq.add(firstBranch);
            }
            allBenches.add(bench);
        }

        // 4. Room ki 15 benches (30 students: 5 rows x 3 benches = 5x6 matrix)
        List<List<List<Student>>> rooms = new ArrayList<>();
        int benchesPerRoom = 15;
        for (int i = 0; i < allBenches.size(); i += benchesPerRoom) {
            rooms.add(allBenches.subList(i, Math.min(i + benchesPerRoom, allBenches.size())));
        }

        model.addAttribute("students", repo.findAll());
        model.addAttribute("student", new Student());
        model.addAttribute("rooms", rooms);
        model.addAttribute("selectedYear", year);
        model.addAttribute("totalYearStudents", yearStudents.size());
        model.addAttribute("activeTab", "seating");
        return "students";
    }
}