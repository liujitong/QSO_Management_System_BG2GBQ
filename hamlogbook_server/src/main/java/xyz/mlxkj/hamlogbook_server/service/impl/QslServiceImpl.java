package xyz.mlxkj.hamlogbook_server.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Qsl;
import xyz.mlxkj.hamlogbook_server.dao.QslMapper;
import xyz.mlxkj.hamlogbook_server.service.IQslService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 刘纪彤
 * @since 2024-10-05
 */
@Service
public class QslServiceImpl extends ServiceImpl<QslMapper, Qsl> implements IQslService {
    @Autowired
    private QslMapper qslMapper;
    @Override
    public Result getByQslno(String qslno) {
        //通过Qslno查询
        Qsl qsl = qslMapper.selectByQslno(qslno);
        //判定是否查询到
        if(qsl != null){
            return Result.success(qsl);
        }else{
            return Result.fail("查询失败");
        }
    }
}
