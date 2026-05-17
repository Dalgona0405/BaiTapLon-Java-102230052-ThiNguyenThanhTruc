package _BaiTapLon;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class BLL {

    private static final String GEMINI_API_KEY = "AIzaSyD3_DIVdmYnFud24DEsMCuUIigj9mGATeY";

    public static String callAI(String prompt) throws Exception {
        String cleanPrompt = prompt.replace("\"", "\\\"").replace("\n", " ");
        String requestBody = "{\"contents\":[{\"parts\":[{\"text\":\"" + cleanPrompt + "\"}]}]}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + GEMINI_API_KEY))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();
        
        HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        
        String responseString = response.body();
        String decodedResponse = responseString.replace("\\n", "\n").replace("\\\"", "\"").replace("\\u003c", "<").replace("\\u003e", ">").replace("\\t", "\t");

        String[] parts = decodedResponse.split("\"text\": \"");
        if (parts.length > 1) {
            String content = parts[1];
            int lastQuote = content.lastIndexOf("\"");
            if (lastQuote > 0) return content.substring(0, lastQuote).trim();
        }
        return "Lỗi: Không lấy được dữ liệu từ AI.";
    }

    public static String checkCppCode(String cppCode, String testInput, String expectedOutput) throws Exception {
        java.io.FileWriter fileWriter = new java.io.FileWriter("temp.cpp");
        fileWriter.write(cppCode);
        fileWriter.close();

        if (new ProcessBuilder("g++", "temp.cpp", "-o", "temp.exe").start().waitFor() != 0)
            return "CE";

        Process runProcess = new ProcessBuilder("temp.exe").start();
        long startTime = System.currentTimeMillis();

        java.io.BufferedWriter inputWriter = new java.io.BufferedWriter(new java.io.OutputStreamWriter(runProcess.getOutputStream()));
        inputWriter.write(testInput + "\n");
        inputWriter.flush();
        inputWriter.close();

        boolean finished = runProcess.waitFor(2, java.util.concurrent.TimeUnit.SECONDS);
        long endTime = System.currentTimeMillis();

        if (!finished) {
            runProcess.destroy();
            return "TLE";
        }

        java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(runProcess.getInputStream()));
        StringBuilder outputBuilder = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) outputBuilder.append(line).append("\n");

        String actualOutput = outputBuilder.toString().trim();
        String expectedTrimmed = expectedOutput.trim();

        String report = "Thời gian: " + (endTime - startTime) + " ms | Output in ra:[" + actualOutput + "] | Chuẩn:[" + expectedTrimmed + "]<br>";
        
        if (actualOutput.equals(expectedTrimmed)) {
            return "AC|" + report;
        } else {
            return "WA|" + report;
        }
    }
    
    public static void initSystem() throws Exception {
    	DAL.initDatabase();
    }
    
    public static void saveProblem(String desc, String in, String out) throws Exception {
    	DAL.insertProblem(desc, in, out);
    }
    
    public static List<Problem> getAllProblems() throws Exception {
    	return DAL.getAllProblems();
    }
    
    public static void updateProblem(int id, String desc, String in, String out) throws Exception {
    	DAL.updateProblem(id, desc, in, out);
    }
    
    public static void deleteProblem(int id) throws Exception {
    	DAL.deleteProblem(id);
    }
}