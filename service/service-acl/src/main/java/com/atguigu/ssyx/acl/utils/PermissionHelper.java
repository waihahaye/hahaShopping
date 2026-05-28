package com.atguigu.ssyx.acl.utils;

import com.atguigu.ssyx.common.model.acl.Permission;

import java.util.ArrayList;
import java.util.List;

/**
 * ClassName: buildPermission
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/4 14:05
 * @Version 1.0
 */
public class PermissionHelper {
    public static List<Permission> buildPermission(List<Permission> AllPermissions) {
        ArrayList<Permission> trees = new ArrayList<>();
        for (Permission permission : AllPermissions) {
            if (permission.getPid() == 0) {
                permission.setLevel(1);
                trees.add(findChildren(permission,AllPermissions));
            }
        }
        return trees;
    }

    private static Permission findChildren(Permission permission,List<Permission> AllPermissions) {
        permission.setChildren(new ArrayList<Permission>());
        for (Permission it :AllPermissions){
            if(permission.getId()==it.getPid()){
               it.setLevel(permission.getLevel()+1);
               permission.getChildren().add(findChildren(it,AllPermissions));
            }
        }
        return permission;
    }
}
