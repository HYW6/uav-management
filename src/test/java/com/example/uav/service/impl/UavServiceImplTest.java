package com.example.uav.service.impl;

import com.example.uav.domain.Uav;
import com.example.uav.repository.UavMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UavServiceImplTest {

    @Mock
    private UavMapper uavMapper;

    @Mock
    private UavAiGenerator aiGenerator;

    @InjectMocks
    private UavServiceImpl uavService;

    private Uav sampleUav;

    @BeforeEach
    void setUp() {
        sampleUav = new Uav();
        sampleUav.setId(1L);
        sampleUav.setUavCode("UAV-001");
        sampleUav.setModel("Mavic 3");
        sampleUav.setManufacturer("DJI");
        sampleUav.setStatus(1);
    }

    @Test
    void shouldListAllUavs() {
        when(uavMapper.findAll()).thenReturn(Arrays.asList(sampleUav));

        List<Uav> result = uavService.listAll();

        assertEquals(1, result.size());
        assertEquals("UAV-001", result.get(0).getUavCode());
        verify(uavMapper).findAll();
    }

    @Test
    void shouldGetUavById() {
        when(uavMapper.findById(1L)).thenReturn(sampleUav);

        Uav result = uavService.getById(1L);

        assertNotNull(result);
        assertEquals("UAV-001", result.getUavCode());
        verify(uavMapper).findById(1L);
    }

    @Test
    void shouldSearchByKeyword() {
        when(uavMapper.searchByModel("Mavic")).thenReturn(Arrays.asList(sampleUav));

        List<Uav> result = uavService.search("Mavic");

        assertEquals(1, result.size());
        verify(uavMapper).searchByModel("Mavic");
    }

    @Test
    void shouldForceManualFlagOnAdd() {
        Uav input = new Uav();
        input.setAiGenerated(1);  // attempt to fake AI flag

        uavService.add(input);

        assertEquals(0, input.getAiGenerated(), "add() must force aiGenerated=0");
        verify(uavMapper).insert(input);
    }

    @Test
    void shouldUpdateAndReturnFresh() {
        Uav input = new Uav();
        input.setModel("New Model");
        when(uavMapper.findById(1L)).thenReturn(sampleUav);

        uavService.update(1L, input);

        verify(uavMapper).update(input);
        assertEquals(1L, input.getId());
        verify(uavMapper).findById(1L);
    }

    @Test
    void shouldSoftDelete() {
        uavService.delete(1L);

        verify(uavMapper).deleteById(1L);
    }

    @Test
    void shouldAiGenerateCorrectCount() {
        when(uavMapper.countAll()).thenReturn(10);
        when(aiGenerator.generate(anyInt())).thenReturn(sampleUav);

        List<Uav> result = uavService.aiGenerate(5);

        assertEquals(5, result.size());
        verify(uavMapper, times(5)).insert(any(Uav.class));
        verify(aiGenerator, times(5)).generate(anyInt());
    }
}
