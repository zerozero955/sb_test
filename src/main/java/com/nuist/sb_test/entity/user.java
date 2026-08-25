package com.nuist.sb_test.entity;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class user {
    private String name;
    private Integer age;
    private String gender;
    private String like;
    private List<String> hobbies;
    private String education;
}
