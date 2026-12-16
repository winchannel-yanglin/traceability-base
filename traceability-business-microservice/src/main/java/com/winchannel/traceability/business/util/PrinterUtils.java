package com.winchannel.traceability.business.util;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.winchannel.traceability.commons.domain.traceability.dto.PrinterDto;
import org.springframework.stereotype.Component;

/**
 * @Auther: ly
 * @Date: 2022/03/  10/9:30
 * @Description: TODO
 */
@Component
public class PrinterUtils {



    public  void tscPrinter(PrinterDto printerDto){
        System.setProperty("jna.encoding", "GBK");// 支持中文
        TscLibDll.INSTANCE.openport(printerDto.getPrinterName());//打印机型号
        TscLibDll.INSTANCE.setup("70","40","5","8","0","2","0");
        TscLibDll.INSTANCE.clearbuffer();
        TscLibDll.INSTANCE.sendcommand("TEXT 300 70 36 0 0 0 arial"+ "办公耗材-标签纸");
        TscLibDll.INSTANCE.printerfont ("70", "175", "TSS24.BF2", "0", "1", "1", "门店名："+printerDto.getStoreName());
        TscLibDll.INSTANCE.printerfont ("70", "100", "TSS24.BF2", "0", "1", "1", "轮胎数："+printerDto.getQuantity());
        TscLibDll.INSTANCE.printerfont ("70", "25", "TSS24.BF2", "0", "1", "1", "订单号："+printerDto.getOrderCode());
        TscLibDll.INSTANCE.printlabel("1", "1");
        TscLibDll.INSTANCE.closeport();

    }
}
