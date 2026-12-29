package com.nsnn.andante.user.repository;

import com.nsnn.andante.user.entity.UserExp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserExpRepository extends JpaRepository<UserExp, Long> {
    List<UserExp> findByUser_Id(Long user_id);
}
