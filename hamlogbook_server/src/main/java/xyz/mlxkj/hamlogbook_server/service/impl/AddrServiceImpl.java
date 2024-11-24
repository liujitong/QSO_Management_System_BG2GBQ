package xyz.mlxkj.hamlogbook_server.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Addr;
import xyz.mlxkj.hamlogbook_server.dao.AddrMapper;
import xyz.mlxkj.hamlogbook_server.service.IAddrService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 刘纪彤
 * @since 2024-11-22
 */
@Service
public class AddrServiceImpl extends ServiceImpl<AddrMapper, Addr> implements IAddrService {

    @Autowired
    private AddrMapper addrMapper;
    @Override
    public Result getAddr(String callsign) {
        //根据callsign查询addr
        Addr addr = addrMapper.selectById(callsign);
        if(addr == null){
            return Result.fail("无此地址");
        }
        return Result.success(addr);

    }
}
