package com.codecollab.config;

import com.codecollab.common.enums.Difficulty;
import com.codecollab.common.enums.Role;
import com.codecollab.problem.entity.Problem;
import com.codecollab.problem.entity.TestCase;
import com.codecollab.problem.repository.ProblemRepository;
import com.codecollab.problem.repository.TestCaseRepository;
import com.codecollab.user.entity.User;
import com.codecollab.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProblemRepository problemRepository;
    private final TestCaseRepository testCaseRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.save(User.builder()
                    .username("admin")
                    .email("admin@codecollab.dev")
                    .passwordHash(passwordEncoder.encode("Admin@123"))
                    .displayName("Admin")
                    .role(Role.ADMIN)
                    .build());
            userRepository.save(User.builder()
                    .username("demo")
                    .email("demo@codecollab.dev")
                    .passwordHash(passwordEncoder.encode("Demo@1234"))
                    .displayName("Demo User")
                    .role(Role.USER)
                    .build());
        }

        if (problemRepository.count() == 0) {
            Problem twoSum = Problem.builder()
                    .title("Two Sum")
                    .description("Given an array of integers nums and an integer target, return indices of the two numbers such that they add up to target.")
                    .difficulty(Difficulty.EASY)
                    .tags(List.of("array", "hash-table"))
                    .constraints("2 <= nums.length <= 10^4")
                    .examples("Input: nums = [2,7,11,15], target = 9\nOutput: [0,1]")
                    .starterCodeJava("class Solution {\n    public int[] twoSum(int[] nums, int target) {\n        // Your code here\n        return new int[]{0, 0};\n    }\n}")
                    .starterCodePython("def two_sum(nums, target):\n    pass")
                    .starterCodeCpp("#include <vector>\nusing namespace std;\nclass Solution {\npublic:\n    vector<int> twoSum(vector<int>& nums, int target) {\n        return {};\n    }\n};")
                    .published(true)
                    .build();
            twoSum = problemRepository.save(twoSum);

            testCaseRepository.save(TestCase.builder()
                    .problem(twoSum)
                    .input("2 7 11 15\n9")
                    .expectedOutput("[0,1]")
                    .hidden(false)
                    .orderIndex(0)
                    .build());
        }
    }
}
