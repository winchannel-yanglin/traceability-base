package com.winchannel.traceability.business.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.winchannel.traceability.business.mapper.SpeGyTraceSyncQrcodeVerMapper;
import com.winchannel.traceability.commons.domain.traceability.model.SpeGyTraceSyncQrcodeVer;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmQrCodeVer;
import com.winchannel.traceability.business.mapper.TraceMdmQrCodeVerMapper;
import com.winchannel.traceability.business.service.TraceMdmQrCodeVerService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author lijiasen
 * @since 2021-05-12
 */
@Service
public class TraceMdmQrCodeVerServiceImpl extends ServiceImpl<TraceMdmQrCodeVerMapper, TraceMdmQrCodeVer> implements TraceMdmQrCodeVerService {
    @Resource
    private SpeGyTraceSyncQrcodeVerMapper speGyTraceSyncQrcodeVerMapper;
    @Resource
    private TraceMdmQrCodeVerMapper traceMdmQrCodeVerMapper;


    @Override
    public void syncVerDate() {
        List<SpeGyTraceSyncQrcodeVer> speGyTraceSyncQrcodeVerList = speGyTraceSyncQrcodeVerMapper.queryVerData();
//        List<TraceMdmQrCodeVer> traceMdmQrCodeVerList = new ArrayList<>();
//        List<TraceMdmQrCodeVer> traceMdmQrCodeVers =new ArrayList<>();
        if (speGyTraceSyncQrcodeVerList != null && speGyTraceSyncQrcodeVerList.size() > 0) {
            for (SpeGyTraceSyncQrcodeVer speGyTraceSyncQrcodeVer : speGyTraceSyncQrcodeVerList) {
                TraceMdmQrCodeVer traceMdmQrCodeVer = new TraceMdmQrCodeVer();
                traceMdmQrCodeVer.setVersion(speGyTraceSyncQrcodeVer.getVersion());
                traceMdmQrCodeVer.setGycode(speGyTraceSyncQrcodeVer.getGycode());
                traceMdmQrCodeVer.setSaleCountry(speGyTraceSyncQrcodeVer.getSale_country());
                traceMdmQrCodeVer.setValidTo(speGyTraceSyncQrcodeVer.getValid_to());
                traceMdmQrCodeVer.setValidFrom(speGyTraceSyncQrcodeVer.getValid_from());
                traceMdmQrCodeVer.setCreated(speGyTraceSyncQrcodeVer.getCreated());
                traceMdmQrCodeVer.setUpdated(speGyTraceSyncQrcodeVer.getUpdated());
                QueryWrapper<TraceMdmQrCodeVer> qw = new QueryWrapper<>();
                qw.eq("version",speGyTraceSyncQrcodeVer.getVersion());
                qw.eq("sale_country",speGyTraceSyncQrcodeVer.getSale_country());
                TraceMdmQrCodeVer mdmQrCodeVer = traceMdmQrCodeVerMapper.selectOne(qw);
                if (mdmQrCodeVer == null){
                    traceMdmQrCodeVerMapper.insert(traceMdmQrCodeVer);

//                traceMdmQrCodeVerList.add(traceMdmQrCodeVer);
            }else {
                    if (!mdmQrCodeVer.getGycode().equals(speGyTraceSyncQrcodeVer.getGycode())){
                        UpdateWrapper<TraceMdmQrCodeVer> uw = new UpdateWrapper<>();
                        uw.eq("version",mdmQrCodeVer.getVersion());
                        uw.eq("sale_country",mdmQrCodeVer.getSaleCountry());
                        traceMdmQrCodeVerMapper.update(traceMdmQrCodeVer,uw);
                    }
                }
//            int batchSize = 100;
//            int total = traceMdmQrCodeVerList.size();
//            int page = total / batchSize;
//            if (total % batchSize != 0) {
//                page += 1;
//            }
//            for (int i = 0; i < page; i++) {
//                int start = i * batchSize;
//                int end = (i + 1) * batchSize;
//                if (end > total) {
//                    end = total;
//                }
//                traceMdmQrCodeVers = traceMdmQrCodeVerList.subList(start, end);
//                traceMdmQrCodeVerMapper.insertBatch(traceMdmQrCodeVers);
            }
        }

    }


}
