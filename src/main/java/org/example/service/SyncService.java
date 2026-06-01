package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.SyncData;
import org.example.dto.TaskDTO;
import org.example.entity.*;
import org.example.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SyncService {

    private final TaskRepository taskRepository;
    private final FocusRecordRepository focusRecordRepository;
    private final AchievementRepository achievementRepository;
    private final JournalEntryRepository journalEntryRepository;
    private final UserSettingsRepository userSettingsRepository;

    @Transactional
    public void upload(Long userId, SyncData data) {
        // 1. 同步任务（全量替换）
        if (data.getTasks() != null) {
            taskRepository.deleteByUserId(userId);
            List<Task> tasks = data.getTasks().stream().map(dto -> Task.builder()
                    .userId(userId)
                    .text(dto.getText())
                    .done(dto.getDone())
                    .tag(dto.getTag())
                    .priority(dto.getPriority())
                    .remindTime(dto.getRemindTime())
                    .sortOrder(dto.getSortOrder())
                    .build()
            ).collect(Collectors.toList());
            taskRepository.saveAll(tasks);
        }

        // 2. 同步专注记录（增量追加）
        if (data.getFocusRecords() != null) {
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            List<FocusRecord> records = data.getFocusRecords().stream().map(dto -> FocusRecord.builder()
                    .userId(userId)
                    .startedAt(LocalDateTime.parse(dto.getStartedAt(), dtf))
                    .endedAt(LocalDateTime.parse(dto.getEndedAt(), dtf))
                    .duration(dto.getDuration())
                    .mode(dto.getMode())
                    .tag(dto.getTag())
                    .build()
            ).collect(Collectors.toList());
            focusRecordRepository.saveAll(records);
        }

        // 3. 同步成就
        if (data.getAchievements() != null) {
            for (String achKey : data.getAchievements()) {
                if (!achievementRepository.existsByUserIdAndAchKey(userId, achKey)) {
                    achievementRepository.save(Achievement.builder()
                            .userId(userId)
                            .achKey(achKey)
                            .build());
                }
            }
        }

        // 4. 同步日记
        if (data.getJournal() != null) {
            List<JournalEntry> entries = data.getJournal().stream().map(dto -> JournalEntry.builder()
                    .userId(userId)
                    .content(dto.getText())
                    .tag(dto.getTag())
                    .sessions(dto.getSessions())
                    .build()
            ).collect(Collectors.toList());
            journalEntryRepository.saveAll(entries);
        }
    }

    @Transactional(readOnly = true)
    public SyncData download(Long userId) {
        SyncData data = new SyncData();

        // 1. 任务
        List<Task> tasks = taskRepository.findByUserIdOrderBySortOrderAscCreatedAtDesc(userId);
        data.setTasks(tasks.stream().map(t -> TaskDTO.builder()
                .id(t.getId())
                .text(t.getText())
                .done(t.getDone())
                .tag(t.getTag())
                .priority(t.getPriority())
                .remindTime(t.getRemindTime())
                .sortOrder(t.getSortOrder())
                .build()
        ).collect(Collectors.toList()));

        // 2. 成就
        List<Achievement> achs = achievementRepository.findByUserId(userId);
        data.setAchievements(achs.stream().map(Achievement::getAchKey).collect(Collectors.toList()));

        // 3. 日记
        List<JournalEntry> journals = journalEntryRepository.findByUserIdOrderByCreatedAtDesc(userId);
        data.setJournal(journals.stream().map(j -> SyncData.JournalDTO.builder()
                .date(j.getCreatedAt().toLocalDate().toString())
                .time(j.getCreatedAt().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")))
                .text(j.getContent())
                .tag(j.getTag())
                .sessions(j.getSessions())
                .build()
        ).collect(Collectors.toList()));

        // 4. 设置
        userSettingsRepository.findById(userId).ifPresent(settings -> {
            Map<String, Object> s = new HashMap<>();
            s.put("theme", settings.getTheme());
            s.put("scene", settings.getScene());
            s.put("focusDur", settings.getFocusDur());
            s.put("shortDur", settings.getShortDur());
            s.put("longDur", settings.getLongDur());
            s.put("goal", settings.getGoal());
            s.put("chime", settings.getChime());
            s.put("autoStart", settings.getAutoStart());
            data.setSettings(s);
        });

        return data;
    }
}
