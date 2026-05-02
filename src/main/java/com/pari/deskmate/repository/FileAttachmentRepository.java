package com.pari.deskmate.repository;

import com.pari.deskmate.model.FileAttachment;
import com.pari.deskmate.model.Note;
import com.pari.deskmate.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FileAttachmentRepository extends JpaRepository<FileAttachment, Long> {

    List<FileAttachment> findByNote(Note note);

    List<FileAttachment> findByUser(User user);
}
