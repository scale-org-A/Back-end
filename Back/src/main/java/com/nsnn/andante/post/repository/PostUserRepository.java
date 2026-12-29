package com.nsnn.andante.post.repository;

import com.nsnn.andante.post.entity.PostUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PostUserRepository extends JpaRepository<PostUser, Long> {

}
