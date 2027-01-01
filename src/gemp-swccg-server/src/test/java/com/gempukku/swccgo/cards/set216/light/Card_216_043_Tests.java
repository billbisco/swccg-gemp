package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Tatooine: Obi-Wan's Hut */
public class Card_216_043_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jedi", "216_36"); // Master Kenobi
                    put("communing", "216_24"); // Communing
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "216_43"); // Tatooine: Obi-Wan's Hut
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
                    put("zuckuss", "223_3"); // Zuckuss With Snare Rifle
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void TatooineObiWansHutStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tatooine: Obi-Wan's Hut", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("card"), Icon.LIGHT_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EXTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    private VirtualTableScenario Communing(boolean communing) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        if (communing) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("communing"));
            scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard("jedi"));
        }
        return scn;
    }
    private boolean DarkSideMayForceDrain(boolean communing) {
        var scn = Communing(communing);
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn.DSForceDrainAvailable(scn.GetLSCard("card"));
    }
    @Test
    public void TatooineObiWansHutPreventsForceDrainHereWhileObiWanCommuning() {
        assertTrue(DarkSideMayForceDrain(false));
        assertFalse(DarkSideMayForceDrain(true));
    }

    private VirtualTableScenario PermanentWeaponDestiny(boolean communing) {
        var scn = Communing(communing);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("zuckuss"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(scn.GetDSCard("zuckuss"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        return scn;
    }
    @Test
    public void TatooineObiWansHutMaySubtractTwoFromPermanentWeaponDestinyWhileObiWanCommuning() {
        var scn = PermanentWeaponDestiny(true);
        for (int i = 0; i < 30 && !(scn.GetDecidingPlayer().equals(scn.LS) && scn.LSCardActionAvailable(scn.GetLSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("luke")));
    }
    @Test
    public void TatooineObiWansHutMayNotSubtractFromWeaponDestinyOtherwiseOrMayDecline() {
        for (boolean communing : new boolean[]{true, false}) {
            var scn = PermanentWeaponDestiny(communing);
            boolean offered = false;
            while (scn.GetCurrentDecision().getText().contains("esponses")) {
                offered |= scn.GetDecidingPlayer().equals(scn.LS) && scn.LSCardActionAvailable(scn.GetLSCard("card"));
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
            assertEquals(communing, offered);
            assertFalse(scn.IsParticipatingInBattle(scn.GetLSCard("luke")));
        }
    }
}
