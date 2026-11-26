package com.sashka11111.randomizer;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@WebServlet("/randomizer")
public class RandomizerServlet extends HttpServlet {

    private final Random rnd = new Random();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendRedirect("index.html");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        String text;
        try {
            String action = req.getParameter("action");
            if ("users".equals(action)) text = users(req);
            else if ("numbers".equals(action)) text = numbers(req);
            else if ("nearest".equals(action)) text = nearest(req);
            else throw new IllegalArgumentException("Невідома операція.");
        } catch (IllegalArgumentException e) {
            text = "<p style='color:red'>Помилка: " + esc(e.getMessage()) + "</p>";
        }

        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html><html lang='uk'><head><meta charset='UTF-8'>"
                + "<title>Результат</title></head><body style='font-family:sans-serif;margin:30px'>"
                + "<h2>Результат</h2>" + text
                + "<p><a href='index.html'>Назад</a></p></body></html>");
    }

    private String users(HttpServletRequest req) {
        List<String> list = new ArrayList<>();
        String raw = req.getParameter("users");
        if (raw != null) {
            for (String s : raw.split("[,;\\r\\n]+")) {
                s = s.trim();
                if (!s.isEmpty() && !list.contains(s)) list.add(s);
            }
        }
        int count = toInt(req.getParameter("count"), "Кількість");
        if (list.isEmpty()) throw new IllegalArgumentException("Введіть список користувачів.");
        if (count < 1 || count > list.size())
            throw new IllegalArgumentException("Кількість має бути від 1 до " + list.size() + ".");

        Collections.shuffle(list, rnd);
        StringBuilder sb = new StringBuilder("<p>Обрані користувачі:</p><ol>");
        for (String u : list.subList(0, count)) sb.append("<li>").append(esc(u)).append("</li>");
        return sb.append("</ol>").toString();
    }

    private String numbers(HttpServletRequest req) {
        int min = toInt(req.getParameter("min"), "Від");
        int max = toInt(req.getParameter("max"), "До");
        int count = toInt(req.getParameter("count"), "Кількість");
        checkRange(min, max);
        if (count < 1 || count > 1000) throw new IllegalArgumentException("Кількість має бути від 1 до 1000.");

        StringBuilder sb = new StringBuilder("<p>Випадкові числа з [" + min + "; " + max + "]:</p><ol>");
        for (int i = 0; i < count; i++) sb.append("<li>").append(random(min, max)).append("</li>");
        return sb.append("</ol>").toString();
    }

    private String nearest(HttpServletRequest req) {
        int min = toInt(req.getParameter("min"), "Від");
        int max = toInt(req.getParameter("max"), "До");
        int count = toInt(req.getParameter("count"), "Кількість");
        checkRange(min, max);
        if (count < 1 || count > 1000) throw new IllegalArgumentException("Кількість має бути від 1 до 1000.");

        List<Integer> values = new ArrayList<>();
        String raw = req.getParameter("values");
        if (raw != null) {
            for (String s : raw.trim().split("[,;\\s]+")) {
                if (!s.isEmpty()) values.add(toInt(s, "Число «" + s + "»"));
            }
        }
        if (values.isEmpty()) throw new IllegalArgumentException("Введіть список чисел.");

        StringBuilder sb = new StringBuilder("<table border='1' cellpadding='6' style='border-collapse:collapse'>"
                + "<tr><th>Випадкове число</th><th>Найближче зі списку</th></tr>");
        for (int i = 0; i < count; i++) {
            int target = random(min, max);
            long best = Long.MAX_VALUE;
            List<Integer> near = new ArrayList<>();
            for (int v : values) {
                long d = Math.abs((long) v - target);
                if (d < best) { best = d; near.clear(); near.add(v); }
                else if (d == best && !near.contains(v)) near.add(v);
            }
            sb.append("<tr><td>").append(target).append("</td><td>").append(near).append("</td></tr>");
        }
        return sb.append("</table>").toString();
    }

    private int random(int min, int max) {
        return (int) (min + (long) (rnd.nextDouble() * ((long) max - min + 1)));
    }

    private void checkRange(int min, int max) {
        if (min > max) throw new IllegalArgumentException("«Від» не може бути більше за «До».");
    }

    private int toInt(String s, String field) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(field + ": введіть ціле число.");
        }
    }

    private String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
