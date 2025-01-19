package xyz.mlxkj.hamlogbook_server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.dao.UserMapper;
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
 * @since 2025-01-02
 */
@Service
public class AddrServiceImpl extends ServiceImpl<AddrMapper, Addr> implements IAddrService {

    @Autowired
    private AddrMapper addrMapper;
    @Autowired
    private UserMapper userMapper;

    @Override
    public Result getList(Integer currentPage, Integer pageSize, String userId) {
        //分页
        Page<Addr> page = new Page<>(currentPage, pageSize);
        //查询条件
        QueryWrapper<Addr> queryWrapper = new QueryWrapper<>();
        // 判断是否有用户ID
        if (userId != null && !userId.equals("")) {
            queryWrapper.eq("userid", userId);
        }
        //按照userid排序
        queryWrapper.orderByAsc("userid");
        //查询
        IPage<Addr> addrData = addrMapper.selectPage(page, queryWrapper);
        //判断是否查询到
        if (addrData == null || addrData.getRecords().isEmpty()) {
            return Result.fail("NoData");
        }
        return Result.success(addrData);
    }

    @Override
    public Result add(Addr addr) {
        //判断传过来的ID信息是否为空
        if (addr.getUserid() == null || addr.getUserid().equals("")) {
            return Result.fail("UserId is null");
        }
        //判断此ID是否已经对应地址信息
        QueryWrapper<Addr> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userid", addr.getUserid());
        Addr addrData = addrMapper.selectOne(queryWrapper);
        //判断是否再User表中存在此ID，如果不存在返回错误
        if (userMapper.selectByUserid(addr.getUserid()) == null) {
            return Result.fail("UserId is not exist");
        }
        //存在就更新
        if (addrData != null) {
            addr.setUserid(addrData.getUserid());
            return addrMapper.updateById(addr) > 0 ? Result.success("Update success") : Result.fail("Update failed");
        }
        //不存在就添加
        return addrMapper.insert(addr) > 0 ? Result.success("Add success") : Result.fail("Add failed");
    }

    @Override
    public Result getAddr(String userId) {
        //判断传过来的ID信息是否为空
        if (userId == null || userId.equals("")) {
            return Result.fail("UserId is null");
        }
        //查询该ID的地址信息
        QueryWrapper<Addr> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userid", userId);
        Addr addrData = addrMapper.selectOne(queryWrapper);
        //判断是否查询到
        if (addrData == null) {
            return Result.fail("NoData");
        }
        return Result.success(addrData);
    }

    @Override
    public Result update(Addr addr) {
        //如果传过来的ID查询不到原有的地址信息，就创建一个新的地址信息
        if (addrMapper.selectById(addr.getUserid()) == null) {
            return addrMapper.insert(addr) > 0 ? Result.success("Add success") : Result.fail("Add failed");
        }
        //更新地址信息
        return addrMapper.updateById(addr) >0 ? Result.success("Update success") : Result.fail("Update failed");
    }
}
