package xyz.mlxkj.hamlogbook_server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Freq;
import xyz.mlxkj.hamlogbook_server.dao.FreqMapper;
import xyz.mlxkj.hamlogbook_server.service.IFreqService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
@Service
public class FreqServiceImpl extends ServiceImpl<FreqMapper, Freq> implements IFreqService {

    @Autowired
    private FreqMapper freqMapper;

    @Override
    public Result getList(Integer currentPage, Integer pageSize, String name) {
        Page<Freq> page = new Page<>(currentPage, pageSize);
        //查询条件
        QueryWrapper<Freq> queryWrapper = new QueryWrapper<>();
        // 判断是否有名称
        if (name != null && !name.equals("")) {
            queryWrapper.like("name", name);
        }
        //按名称排序
        queryWrapper.orderByAsc("name");
        //排除所有name==数字的频率"\\d+(\\.\\d+)?"
        queryWrapper.apply("name NOT REGEXP '^[0-9]+(\\.[0-9]+)?$'");


        //查询
        IPage<Freq> freqData = freqMapper.selectPage(page, queryWrapper);
        //判断是否查询到
        if (freqData == null || freqData.getRecords().isEmpty()) {
            return Result.fail("NoData");
        }

        return Result.success(freqData);
    }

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
