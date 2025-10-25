package com.recruitment.system.model;

import lombok.Data;
import java.util.List;

@Data
public class Experience {
    private List<String> dates;
    private String name;
    private String url;
}