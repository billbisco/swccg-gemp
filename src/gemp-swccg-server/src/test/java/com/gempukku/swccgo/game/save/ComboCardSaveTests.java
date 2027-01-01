package com.gempukku.swccgo.game.save;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** A combo card that has a blueprint of its own for one half (On The Edge & Surprise Assault) does not stop the game from being saved. */
public class ComboCardSaveTests {
    @Test
    public void AGameCanBeSavedAfterSurpriseAssaultOfAComboCard() throws Exception {
        var scn = new VirtualTableScenario(new HashMap<>(Map.of("card", "15_117")), new HashMap<>());
        var card = scn.GetLSCard("card");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(1);
        scn.DSForceDrainAt(site);
        scn.DSPass();
        scn.LSPlayCard(card, "Cancel Force drain");
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(card));

        // The game remembers the action of the last destiny draw, and the action its half of the card
        GameSaveCodec codec = new GameSaveCodec(VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary, ClasspathSaveBuild.get());
        DefaultSwccgGame loaded = codec.read(codec.write(new SaveRoot((DefaultSwccgGame) scn.game(), scn.userFeedback(), Map.of()))).game();
        assertEquals(GameStateHash.of(scn.game()), GameStateHash.of(loaded));
    }
}
