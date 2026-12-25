package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Scarif: Data Vault */
public class Card_209_025_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "209_25"); // Scarif: Data Vault
                    put("stardust", "209_18"); // Stardust
                    put("leia", "1_17"); // Leia Organa
                    put("han", "1_11"); // Han Solo
                    put("lift", "209_27"); // Scarif: Turbolift Complex
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("mon", "6_101"); // Ephant Mon
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ScarifDataVaultStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Scarif: Data Vault", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.DARK_FORCE);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Leia carries Stardust at the Data Vault, next to another Scarif site, and it is Light Side's move phase. */
    private void SkipToMovePhase(VirtualTableScenario scn, boolean opponentOccupies) {
        scn.MoveLocationToTable(scn.GetLSCard("lift"));
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("leia"), scn.GetLSCard("han"));
        if (opponentOccupies) scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("stardust"));
        scn.SkipToPhase(Phase.MOVE);
    }

    @Test
    public void ScarifDataVaultKeepsCharacterWithStardustFromMovingFromHereWhileOpponentOccupies() {
        var scn = GetScenario();
        scn.StartGame();
        SkipToMovePhase(scn, true);
        assertFalse(scn.LSMoveAvailable(scn.GetLSCard("leia")));
        assertTrue(scn.LSMoveAvailable(scn.GetLSCard("han")));
    }

    @Test
    public void ScarifDataVaultLetsCharacterWithStardustMoveFromHereWhileOpponentDoesNotOccupy() {
        var scn = GetScenario();
        scn.StartGame();
        SkipToMovePhase(scn, false);
        assertTrue(scn.LSMoveAvailable(scn.GetLSCard("leia")));
    }

    @Test
    public void ScarifDataVaultCancelsImmunityToAttritionAndEphantMonsGameTextHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("mon"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("vader")) > 0);
        assertFalse(scn.GetDSCard("mon").isGameTextCanceled());
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("vader"), scn.GetDSCard("mon"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("vader")), scn.epsilon);
        assertTrue(scn.GetDSCard("mon").isGameTextCanceled());
    }
}
