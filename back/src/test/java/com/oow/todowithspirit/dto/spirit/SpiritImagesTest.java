package com.oow.todowithspirit.dto.spirit;

import com.oow.todowithspirit.domain.spirit.SpiritSpecies;
import com.oow.todowithspirit.dto.common.AssetResponse;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SpiritImagesTest {

    private SpiritSpecies species(boolean hasMeetImage) {
        SpiritSpecies species = mock(SpiritSpecies.class);
        when(species.getAssetKey()).thenReturn("fire");
        when(species.getImageUrl()).thenReturn("https://cdn/fire.png");
        when(species.getImageFileName()).thenReturn("fire.png");
        when(species.getMeetAssetKey()).thenReturn("fire_meet");
        when(species.getMeetImageUrl()).thenReturn("https://cdn/fire_meet.png");
        when(species.getMeetImageFileName()).thenReturn("fire_meet.png");
        when(species.hasMeetImage()).thenReturn(hasMeetImage);
        return species;
    }

    @Test
    void meet_usesCroppedImageWhenRegistered() {
        AssetResponse image = SpiritImages.meet(species(true));
        assertThat(image.getKey()).isEqualTo("fire_meet");
        assertThat(image.getUrl()).isEqualTo("https://cdn/fire_meet.png");
        assertThat(image.getFileName()).isEqualTo("fire_meet.png");
    }

    @Test
    void meet_fallsBackToMainImageWhenNotRegistered() {
        AssetResponse image = SpiritImages.meet(species(false));
        assertThat(image.getKey()).isEqualTo("fire");
        assertThat(image.getUrl()).isEqualTo("https://cdn/fire.png");
        assertThat(image.getFileName()).isEqualTo("fire.png");
    }
}
