import service.VendingMachineService;
import ui.VendingMachineUI;

public class Main {
    public static void main(String[] args) {
        // 1. 서비스(두뇌) 생성
        VendingMachineService service = new VendingMachineService();
        // 2. UI(화면)에 서비스를 연결해서 생성
        VendingMachineUI ui = new VendingMachineUI(service);

        // 3. 자판기 프로그램 시작
        ui.start();
    }
}