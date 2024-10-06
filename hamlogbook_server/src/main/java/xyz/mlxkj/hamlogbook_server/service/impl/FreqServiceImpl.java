package xyz.mlxkj.hamlogbook_server.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Freq;
import xyz.mlxkj.hamlogbook_server.dao.FreqMapper;
import xyz.mlxkj.hamlogbook_server.service.IFreqService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 刘纪彤
 * @since 2024-10-04
 */
@Service
public class FreqServiceImpl extends ServiceImpl<FreqMapper, Freq> implements IFreqService {
    @Autowired
    private FreqMapper freqMapper;
    @Override
    public Result getByName(String name) {
        //通过Name查询
        Freq freq = freqMapper.selectByName(name);
        //判定是否查询到
        if(freq != null){
            return Result.success(freq);
        }else{
            return Result.fail("查询失败");
        }

    }
}
