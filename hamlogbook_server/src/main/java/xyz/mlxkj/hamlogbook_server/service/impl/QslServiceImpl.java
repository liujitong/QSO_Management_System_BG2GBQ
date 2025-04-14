package xyz.mlxkj.hamlogbook_server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Qsl;
import xyz.mlxkj.hamlogbook_server.dao.QslMapper;
import xyz.mlxkj.hamlogbook_server.service.IQslService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
@Service
public class QslServiceImpl extends ServiceImpl<QslMapper, Qsl> implements IQslService {
    @Autowired
    private QslMapper qslMapper;
    @Override
    public Result getList(Integer currentPage, Integer pageSize, String qslno) {
        Page<Qsl> page = new Page<>(currentPage, pageSize);
        //查询条件
        QueryWrapper<Qsl> queryWrapper = new QueryWrapper<>();
        // 判断是否有QSL编号
        if (qslno != null && !qslno.equals("")) {
            queryWrapper.like("qslno", qslno);
        }
        //按QSL编号排序
        queryWrapper.orderByAsc("qslno");
        //查询
        IPage<Qsl> qslData = qslMapper.selectPage(page, queryWrapper);
        //判断是否查询到
        if(qslData == null || qslData.getRecords().isEmpty()){
            return Result.fail("NoData");
        }
        return Result.success(qslData);
    }

    @Override
public Result GetAllQslNo() {
    // 查询全部的QSLNo返回前端，根据编号的id由大到小排列，最多100条
    QueryWrapper<Qsl> queryWrapper = new QueryWrapper<>();
    queryWrapper.select("qslno").orderByDesc("qslno");
    List<String> qslNoList = qslMapper.selectList(queryWrapper)
                                       .stream()
                                       .map(Qsl::getQslno)
                                       .collect(Collectors.toList());
    // 判断是否查询到
    if (qslNoList == null || qslNoList.isEmpty()) {
        return Result.fail("NoData");
    }
    return Result.success(qslNoList);
}

    @Override
    public Result getByQslno(String qslno) {
        Qsl qsl = qslMapper.selectById(qslno);
        // 判断是否查询到
        if (qsl == null) {
            return Result.fail("NoData");
        }
        return Result.success(qsl);
    }
}
