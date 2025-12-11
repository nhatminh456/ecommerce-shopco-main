package com.example.Admin.controller;

import com.example.Admin.model.HangHoa;
import com.example.Admin.service.HangHoaService;
import com.example.Admin.service.LoaiService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;

@Controller
@RequestMapping("/products")
public class ProductController {
    @Autowired
    private HangHoaService hangHoaService;

    @Autowired
    private LoaiService loaiService;

    @GetMapping
    public String listProducts(Model model) {
        model.addAttribute("products", hangHoaService.findAll());
        return "products";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("product", new HangHoa());
        model.addAttribute("categories", loaiService.findAll());
        return "product-form";
    }

    @PostMapping("/add")
    public String addProduct(@ModelAttribute HangHoa product, @RequestParam("imageFile") MultipartFile file) {
        // file rỗng thi?
        if (!file.isEmpty()) {
            try {
                // lấy tên gốc của file upload
                String filename = file.getOriginalFilename();
                // tạo đường dẫn lưu file
                Path path = Paths.get("src/main/resources/static/images/" + filename);
                // luu file vào đường dẫn path
                // file.getInputStream(): lấy luồng dữ liệu từ file upload
                // File.copy(): sao chép dữ liệu từ luồng vào đường dẫn, tức ghi file vào folder
                // StandardCopyOption.REPLACE_EXISTING: nếu file đã tồn tại thì ghi đè lên
                Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
                product.setHinh("/images/" + filename);
            } catch (Exception e) {
                // Handle error, perhaps add error message
            }
        }
        hangHoaService.save(product);
        return "redirect:/products";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable int id, Model model) {
        HangHoa product = hangHoaService.findById(id);
        if (product == null) {
            return "redirect:/products";
        }
        model.addAttribute("product", product);
        model.addAttribute("categories", loaiService.findAll());
        return "product-form";
    }

    @PostMapping("/edit/{id}")
    public String editProduct(@PathVariable int id, @ModelAttribute HangHoa product, @RequestParam(value = "imageFile", required = false) MultipartFile file) {
        if (file != null && !file.isEmpty()) {
            try {
                String filename = file.getOriginalFilename();
                Path path = Paths.get("src/main/resources/static/images/" + filename);
                Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
                product.setHinh("/images/" + filename);
            } catch (Exception e) {
                // Handle error
            }
        } else {
            // Keep existing image
            HangHoa existing = hangHoaService.findById(id);
            if (existing != null) {
                product.setHinh(existing.getHinh());
            }
        }
        product.setMahh(id);
        hangHoaService.save(product);
        return "redirect:/products";
    }

    @GetMapping("/delete/{id}")
    public String deleteProduct(@PathVariable int id) {
        hangHoaService.deleteById(id);
        return "redirect:/products";
    }

    @PostMapping("/import")
    public String importProducts(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "File is empty");
            return "redirect:/products";
        }
        // file.getInputStream(): lấy luồng dữ liệu từ file upload
        //WorkbookFactory.create(): tạo workbook từ luồng dữ liệu, tức tự nhận định định dạng file xls hay xlsx
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            // lấy sheet đầu tiên
            Sheet sheet = workbook.getSheetAt(0);
            List<HangHoa> products = new ArrayList<>();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            // i=1 để bỏ qua dòng header
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;// nếu dòng rỗng thì bỏ qua
                HangHoa p = new HangHoa();
                p.setTenhh(getCellValueAsString(row.getCell(0)));
                p.setGiamgia((float) getCellValueAsDouble(row.getCell(1)));
                p.setHinh(getCellValueAsString(row.getCell(2)));
                p.setMaloai((int) getCellValueAsDouble(row.getCell(3)));
                p.setDacbiet((int) getCellValueAsDouble(row.getCell(4)));
                p.setSoluotxem((int) getCellValueAsDouble(row.getCell(5)));
                Cell dateCell = row.getCell(6);
                if (dateCell != null) {
                    // nếu ô là dạng số và định dạng ngày tháng
                    // POI tự động nhận dạng ngày tháng khi ô là số và chuyển về java.util.Date
                    if (dateCell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(dateCell)) {
                        p.setNgaylap(dateCell.getDateCellValue());
                    } else {//Nếu ô chứa chuỗi như "2024-12-01" thì parse bằng SimpleDateFormat
                        String dateStr = getCellValueAsString(dateCell);
                        if (!dateStr.isEmpty()) {
                            p.setNgaylap(sdf.parse(dateStr));
                        }
                    }
                }
                p.setMota(getCellValueAsString(row.getCell(7)));
                p.setTinhtrang((int) getCellValueAsDouble(row.getCell(8)));
                products.add(p);
            }
            hangHoaService.saveAll(products);
            redirectAttributes.addFlashAttribute("message", "Imported " + products.size() + " products successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Import failed: " + e.getMessage());
        }
        return "redirect:/products";
    }

    @GetMapping("/export")
    public void exportProducts(HttpServletResponse response) throws IOException {
        List<HangHoa> products = hangHoaService.findAll();
        // thiết lập thông tin trả về cho trình duyệt
        // Content-Type: báo cho browser biết đây là file Excel .xlsx
        // Content-Disposition: bắt buộc trình duyệt tải file về thay vì hiển thị trên web
        // filename=products.xlsx: tên file tải xuống
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String headerValue = "attachment; filename=products.xlsx";
        response.setHeader("Content-Disposition", headerValue);
        // tạo 1 file excel
        try (Workbook workbook = new XSSFWorkbook()) {
            CreationHelper createHelper = workbook.getCreationHelper();
            // tạo sheet tên là products
            Sheet sheet = workbook.createSheet("Products");

            // Header row
            Row headerRow = sheet.createRow(0);
            String[] columns = {"mahh", "tenhh", "giamgia", "hinh", "maloai", "dacbiet", "soluotxem", "ngaylap", "mota", "tinhtrang"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
            }

            // Date cell style
            CellStyle dateCellStyle = workbook.createCellStyle();
            short dateFormat = createHelper.createDataFormat().getFormat("yyyy-mm-dd");
            dateCellStyle.setDataFormat(dateFormat);

            int rowIdx = 1;
            for (HangHoa product : products) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(product.getMahh());
                row.createCell(1).setCellValue(product.getTenhh() != null ? product.getTenhh() : "");
                row.createCell(2).setCellValue(product.getGiamgia());
                row.createCell(3).setCellValue(product.getHinh() != null ? product.getHinh() : "");
                row.createCell(4).setCellValue(product.getMaloai());
                row.createCell(5).setCellValue(product.getDacbiet());
                row.createCell(6).setCellValue(product.getSoluotxem());
                Cell dateCell = row.createCell(7);
                if (product.getNgaylap() != null) {
                    dateCell.setCellValue(product.getNgaylap());
                    dateCell.setCellStyle(dateCellStyle);
                }
                row.createCell(8).setCellValue(product.getMota() != null ? product.getMota() : "");
                row.createCell(9).setCellValue(product.getTinhtrang());
            }

            // Autosize columns: tự động co giãn độ rộng của cột
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }
            // ghi dữ liệu ra response output stream
            workbook.write(response.getOutputStream());
            // trình duyệt tự tải xuống file excel
            response.getOutputStream().flush();
        }
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue();
            case NUMERIC: return String.valueOf((int) cell.getNumericCellValue());
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            default: return "";
        }
    }

    private double getCellValueAsDouble(Cell cell) {
        if (cell == null) return 0;
        if (cell.getCellType() == CellType.NUMERIC) {
            return cell.getNumericCellValue();
        } else if (cell.getCellType() == CellType.STRING) {
            try {
                return Double.parseDouble(cell.getStringCellValue());
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return 0;
    }
}
