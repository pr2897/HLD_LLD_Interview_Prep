import java.util.HashMap;
import java.util.Map;

enum Role { VIEWER, ADMIN }
record Report(String id, String content) {}

interface ReportService {
    Report getReport(String reportId);
    void deleteReport(String reportId);
}
class RealReportService implements ReportService {
    public Report getReport(String reportId) {
        try {
            System.out.println("Creating real report for reportId: " + reportId);
            String content = "random content.....";
            Thread.sleep(2000);
            return new Report(reportId, content);    
        } catch (Exception e) {
            System.out.println("Something went wrong");
            System.out.println(e.getMessage());
        }
        return null;
    }

    @Override
    public void deleteReport(String reportId) {
        try {
            System.out.println("Deleting report...  " + reportId);
            Thread.sleep(200);    
        } catch (Exception e) {
            System.out.println("Something went wrong while deleting report: " + reportId);
        }
        
    }

}

record User(String name, Role role) {}   // Role: VIEWER, ADMIN

class ReportServiceProxy implements ReportService {
    private final User user;
    private final ReportService real;
    private final Map<String, Report> reports = new HashMap<>();

    public ReportServiceProxy(User user) {
        this.user = user;
        this.real = new RealReportService();
    }
    
    @Override
    public void deleteReport(String reportId) {
        if (user.role() == Role.ADMIN) {
            reports.remove(reportId);
            real.deleteReport(reportId);    
            return;
        }

        System.out.println("Access Denied...");
    }

    @Override
    public Report getReport(String reportId) {
        if (reports.containsKey(reportId)) {
            System.out.println("Returning from proxy... + " + reportId);
            return reports.get(reportId);
        }
        
        Report report = real.getReport(reportId);
        reports.put(reportId, report);
        return report;
    }

    
}

public class C {
    public static void main(String[] args) {
        ReportService service = new ReportServiceProxy(new User("Piyush", Role.ADMIN));
        service.getReport("124");
        service.getReport("124");
        service.getReport("124");
        service.getReport("124");

        service.deleteReport("124");
        service.getReport("124");
        service.getReport("124");
    }
}
