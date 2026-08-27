package com.nuist.sb_test.mapper;

import com.nuist.sb_test.entity.Faq;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface FaqMapper {
    /**
     * 新增FAQ记录写入到t_faq表中
     *
     * @param faq faq请求实体 一般由上层调用层(service层)传递
     * @return 受影响行数
     */
    @Insert("""
                    insert into t_faq(id,category_id,question,answer,status,use_count)
                    values(#{id},#{categoryId},#{question},#{answer},#{status},#{useCount})
            """)
    int insert(Faq faq);

    /**
     * 更新FAQ记录 use_count表示被访问的次数 不应该在这里修改 而是根据用户的检索次数修改
     *
     * @param faq 更新的FAQ实体(必须有id)
     * @return 受影响行数 一般为1 表示更新成功
     */
    @Update("""
                update t_faq set category_id=#{categoryId},question=#{question},
                                 answer=#{answer},status=#{status}
                             where id = #{id}
            """)
    int updateById(Faq faq);

    @Delete("""
                delete from t_faq where id =#{id}
            """)
    int deleteById(@Param("id") String id);

    /**
     * 根据ID查询faq信息
     *
     * @param id 要查询的FAQ id
     * @return 查询到的FAQ对象 如果未找到 则返回null
     */
    @Select("""
            select id,category_id,question,answer,status,use_count
            from t_faq
            where id = #{id}
            """)
    Faq selectById(@Param("id") String id);

    @Select("""
                        select id,category_id,question,answer,status,use_count
                        from t_faq
            """)
    List<Faq> selectAll();

    /**
     * 分页查询FAQ 支持按照分类和关键字进行过滤 这里使用的是动态sql
     * 动态sql会根据用户传递的参数是否为空来动态生成sql语句 会根据categoryId或者是keyword是否为空来决定where后面的条件是否生效
     *
     * @param offset     分页查询的起始位置
     * @param limit      每一页的台数
     * @param categoryId 分类id(可选 为空则不做分类id查询)
     * @param keyword    查询关键字(可选 为空则不做关键字查询)
     * @return 当前页的FAQ数据(默认按照 use_count降序排序 热度优先)
     */
    @Select("""
            <script>
            select id,category_id,question,answer,status,use_count from t_faq
            <where>
                 <if test='categoryId!=null'> and category_id = #{categoryId}</if>
                 <if test='keyword!=null and keyword!=""'>and question like concat('%',#{keyword},'%') </if>
            </where>
                  order by use_count desc limit #{offset},#{limit}
            </script>
            """)
    List<Faq> selectByPage(@Param("offset") int offset,
                           @Param("limit") int limit,
                           @Param("categoryId") Integer categoryId,
                           @Param("keyword") String keyword);

    /**
     * 统计FAQ总数 (支持按照分类和关键字进行筛选)
     *
     * @param categoryId 分类id
     * @param keyword    搜索关键字
     * @return 符合条件的记录总数
     */
    @Select("""
            <script>
            select count(*) from t_faq
            <where>
                 <if test='categoryId!=null'> and category_id = #{categoryId}</if>
                 <if test='keyword!=null and keyword!=""'>and question like concat('%',#{keyword},'%') </if>
            </where>
            </script>
            """)
    int count(@Param("categoryId") Integer categoryId,
              @Param("keyword") String keyword);

    /**
     * 每当有用户检索指定faq的时候 该faq的use_count自增1
     * COALESCE函数对空值进行处理 如果发现use_count为空则返回0否则返回use_count
     *
     * @param id
     * @return
     */
    @Update("""
                update t_faq set use_count = COALESCE(use_count,0)+1
                where id = #{id}
            """)
    int incrementUseCount(@Param("id") String id);
}
