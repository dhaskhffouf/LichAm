package app.licham.lich;

/** Mã thời tiết WMO của Open-Meteo → chữ tiếng Việt và loại biểu tượng. */
public final class MaThoiTiet {
    private MaThoiTiet() {}

    public static final int NANG = 0;
    public static final int IT_MAY = 1;
    public static final int NHIEU_MAY = 2;
    public static final int SUONG = 3;
    public static final int MUA_NHO = 4;
    public static final int MUA = 5;
    public static final int DONG = 6;
    public static final int TUYET = 7;

    public static String moTa(int ma) {
        switch (ma) {
            case 0: return "Trời quang";
            case 1: return "Ít mây";
            case 2: return "Mây rải rác";
            case 3: return "Nhiều mây";
            case 45: case 48: return "Sương mù";
            case 51: case 53: case 55: return "Mưa phùn";
            case 56: case 57: return "Mưa phùn lạnh";
            case 61: return "Mưa nhỏ";
            case 63: return "Mưa vừa";
            case 65: return "Mưa to";
            case 66: case 67: return "Mưa lạnh";
            case 71: case 73: case 75: case 77: return "Tuyết";
            case 80: return "Mưa rào nhẹ";
            case 81: return "Mưa rào";
            case 82: return "Mưa rào lớn";
            case 85: case 86: return "Mưa tuyết";
            case 95: return "Dông";
            case 96: case 99: return "Dông kèm mưa đá";
            default: return "Không rõ";
        }
    }

    public static int loai(int ma) {
        switch (ma) {
            case 0: return NANG;
            case 1: case 2: return IT_MAY;
            case 3: return NHIEU_MAY;
            case 45: case 48: return SUONG;
            case 51: case 53: case 55: case 56: case 57: case 61: case 80: return MUA_NHO;
            case 63: case 65: case 66: case 67: case 81: case 82: return MUA;
            case 95: case 96: case 99: return DONG;
            case 71: case 73: case 75: case 77: case 85: case 86: return TUYET;
            default: return NHIEU_MAY;
        }
    }
}
