package com.example.invictus_shubham.data.repository

class CourseRepository {
    fun getCoursesForBranchAndSemester(branch: String, semester: String): List<String> {
        return when (branch) {
            "计算机科学与技术", "软件工程", "信息安全" -> getComputerCourses(semester)
            else -> emptyList()
        }
    }

    private fun getComputerCourses(semester: String): List<String> {
        return when (semester) {
            "1" -> listOf("数学-1", "基础电工学", "力学", "物理学", "化学")
            "2" -> listOf("数学-2", "C语言程序设计", "工程制图", "物理学", "化学")
            "3" -> listOf("离散数学", "数据结构", "数字逻辑", "线性代数", "概率统计")
            "4" -> listOf("操作系统", "计算机网络", "数据库原理", "软件工程", "算法设计")
            "5" -> listOf("编译原理", "人工智能", "信息安全导论", "面向对象设计", "Web开发")
            "6" -> listOf("移动开发", "云计算", "机器学习", "分布式系统", "项目实践")
            "7" -> listOf("毕业设计", "软件测试", "高级网络", "深度学习", "系统设计")
            "8" -> listOf("毕业论文", "工程管理", "创新创业", "实习报告", "专题研讨")
            else -> emptyList()
        }
    }
}
