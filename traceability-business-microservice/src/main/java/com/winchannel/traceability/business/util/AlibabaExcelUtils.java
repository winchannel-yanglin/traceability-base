package com.winchannel.traceability.business.util;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.VerticalAlignment;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;


/**
 * @Author ljs
 * @Date 2020/10/30
 * @Desc 导入导出excel
 **/
public class AlibabaExcelUtils<T> {

    private static  final Integer sheetMaxDataNum  = 210000;

    /**
     * @Author ljs
     * @Date 2021/8/25
     * @Desc 导出数据 head->导出的实体类 listData->待导出的数据，fileName->文件名
     * @Param [request, response, head, listData, fileName]
     * @Return void
     **/
    public static void exportExcel(
            HttpServletRequest request, HttpServletResponse response,
            Class head, List<?> listData, String fileName) throws IOException {
        ServletOutputStream out = response.getOutputStream();
        response.setContentType("octets/stream;charset=UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + URLEncoder.encode(fileName, "utf-8"));
        EasyExcel.write(out, head)
                .registerWriteHandler(getStyleStrategy())
                .sheet("sheet1")
                .doWrite(listData);
    }

    public static void exportExcelNew(
            HttpServletRequest request, HttpServletResponse response,
            Class head, List<?> listData, String fileName) throws IOException {
        ServletOutputStream out = response.getOutputStream();
        response.setContentType("octets/stream;charset=UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + URLEncoder.encode(fileName, "utf-8"));
        if(CollectionUtils.isEmpty(listData)){
            EasyExcel.write(out, head)
                    .registerWriteHandler(getStyleStrategy())
                    .sheet("sheet1")
                    .doWrite(listData);
        }
        //判断list 数据当list数据操作63000条则进行数据拆分
        int sheetNum = 1;
        if((!CollectionUtils.isEmpty(listData)) && listData.size() > sheetMaxDataNum){
            int size = listData.size();
            int totalnum = size / sheetMaxDataNum;
            if (size % sheetMaxDataNum > 0) {
                totalnum++;
            }
            sheetNum = totalnum;
        }
        List<List<?>>  subList = new ArrayList<>();
        for (int i = 0; i < sheetNum ; i++) {
            int  end = listData.size();
            if(((i+1)*sheetMaxDataNum) >end){
                subList.add(listData.subList((i*sheetMaxDataNum),end));
            }else{
                subList.add(listData.subList((i*sheetMaxDataNum),((i+1)*sheetMaxDataNum)));
            }
        }
        ExecutorService executor = Executors.newFixedThreadPool(sheetNum);
        ExcelWriter excelWriter = EasyExcel.write(out, head).registerWriteHandler(getStyleStrategy()).build();
        // 去调用写入,这里我调用了五次，实际使用时根据数据库分页的总的页数来。这里最终会写到5个sheet里面
        for (int i = 0; i < subList.size(); i++) {
            // 每次都要创建writeSheet 这里注意必须指定sheetNo 而且sheetName必须不一样
            WriteSheet writeSheet = EasyExcel.writerSheet(i, "sheet" + i).build();
            // 分页去数据库查询数据 这里可以去数据库查询每一页的数据
            List<?> data = subList.get(i);
            excelWriter.write(data, writeSheet);
        }
        excelWriter.finish();

    }




    /**
     * @Author ljs
     * @Date 2022/3/14
     * @Desc 导出数据 head->导出的实体类 listData->待导出的数据，fileName->文件名
     * @Param [request, response, head, listData, fileName]
     * @Return void
     **/
    public static void MergeExportExcel(
            HttpServletRequest request, HttpServletResponse response,
            Class head, List<?> listData, String fileName) throws IOException {
        ServletOutputStream out = response.getOutputStream();
        response.setContentType("octets/stream;charset=UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + URLEncoder.encode(fileName, "utf-8"));
        EasyExcel.write(out, head)
                .registerWriteHandler(getStyleStrategy())
                .registerWriteHandler(new MergeStrategy(listData.size(),0,1,2))
                .sheet("sheet1")
                .doWrite(listData);
    }
    
    public static HorizontalCellStyleStrategy getStyleStrategy() {
        // 头的策略
        WriteCellStyle headWriteCellStyle = new WriteCellStyle();
        // 背景设置为灰色
        headWriteCellStyle.setFillForegroundColor(IndexedColors.WHITE.getIndex());
        WriteFont headWriteFont = new WriteFont();
        headWriteFont.setFontHeightInPoints((short) 12);
        headWriteFont.setBold(false);
        // 字体样式
        headWriteFont.setFontName("Calibri");
        headWriteCellStyle.setWriteFont(headWriteFont);
        //自动换行
        headWriteCellStyle.setWrapped(false);
        // 水平对齐方式
        headWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
        // 垂直对齐方式
        headWriteCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);


        // 内容的策略
        WriteCellStyle contentWriteCellStyle = new WriteCellStyle();
        // 这里需要指定 FillPatternType 为FillPatternType.SOLID_FOREGROUND 不然无法显示背景颜色.头默认了 FillPatternType所以可以不指定
        //contentWriteCellStyle.setFillPatternType(FillPatternType.SQUARES);
        // 背景白色
        //contentWriteCellStyle.setFillForegroundColor(IndexedColors.WHITE.getIndex());
        WriteFont contentWriteFont = new WriteFont();
        // 字体大小
//        contentWriteFont.setFontHeightInPoints((short)12);
        // 字体样式
        contentWriteFont.setFontName("Calibri");
        //自动换行
        contentWriteCellStyle.setWrapped(true);
        contentWriteCellStyle.setWriteFont(contentWriteFont);
        // 这个策略是 头是头的样式 内容是内容的样式 其他的策略可以自己实现
        return new HorizontalCellStyleStrategy(headWriteCellStyle, contentWriteCellStyle);
    }
}
