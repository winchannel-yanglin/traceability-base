package com.winchannel.traceability.business.util;

import org.apache.commons.lang3.StringUtils;
import org.jboss.logging.Logger;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;



/**
 * @Auther: 你的名字
 * @Date: 2021/09/23/13:47
 * @Description:
 */
public class FileConverterUtils {
    private static Logger log = Logger.getLogger(FileConverterUtils.class);

    /**
     * 将csv文件转换为txt文件
     * @param csvFile	被转换的csv文件
     * @param txtFileName		转换后的txt文件，若txt文件不存在，则该方法会按照路径新建txt文件，转换后返回该文件
     * @param encoding			CSV文件的编码
     * @return						若传入的csvFileName名或者txtFileName名为空或“”，则返回空
     * @throws IOException
     */
    public static File csvConversionToTxt(File csvFile, String txtFileName,String encoding) throws IOException{
        if( csvFile == null || !StringUtils.isNotBlank(txtFileName) ){
            return null;
        }
        BufferedReader br = null;
        BufferedWriter bw = null;
        File txtFile	=	new File(txtFileName);
        if( !txtFile.isFile() ){
            txtFile.createNewFile();
        }
        try{
            DataInputStream in = new DataInputStream(new FileInputStream(csvFile));
            br	= new BufferedReader(new InputStreamReader(in,encoding));
            bw = new BufferedWriter(new FileWriter(txtFileName));
            String stemp;
            while ((stemp = br.readLine()) != null) {
                bw.write(stemp);
                bw.newLine();
            }
        }catch(IOException e){
            e.printStackTrace();
            log.error(e.getMessage());
        }finally{
            if(br != null){
                br.close();
            }
            if(bw != null){
                bw.flush();
                bw.close();
            }
        }
        return txtFile;
    }

    public static void main(String[] args) {
        try {
            File file = new File("E:\\业务\\主数据\\轮胎代码与标签代码对照关系.csv");
            File file2 = csvConversionToTxt(file, "E:\\业务\\主数据\\轮胎代码与标签代码对照关系.txt", "GB2312");
            String name = file2.getName();
            String substring = name.substring(0, name.lastIndexOf("."));
            System.out.println(substring);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
