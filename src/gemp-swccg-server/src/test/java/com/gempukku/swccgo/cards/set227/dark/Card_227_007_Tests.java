package com.gempukku.swccgo.cards.set227.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_227_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("clanker", "227_7");
                    put("clanker2", "227_7");
                    put("utapau", "227_15");
                    put("geonosis", "227_9");
                    put("ornament", "6_151");
                    put("stormtrooper", "1_194");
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
    public void B1ClankerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("clanker").getBlueprint();

        assertEquals("B1 Clanker", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_6, card.getUniqueness());
        assertEquals(ExpansionSet.SET_27, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertTrue(card.isCardType(CardType.DROID));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_27);
            add(Icon.DROID);
            add(Icon.PRESENCE);
            add(Icon.SEPARATIST);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INFANTRY_BATTLE_DROID);
        }});
    }

    @Test
    public void B1ClankerPowerIsNumberOfSeparatistSystemsOnTable() {
        var scn = GetScenario();
        var clanker = scn.GetDSCard("clanker");
        var utapau = scn.GetDSCard("utapau");
        var geonosis = scn.GetDSCard("geonosis");
        var tatooine = scn.GetLSCard("tatooine");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, clanker);
        scn.MoveLocationToTable(tatooine);
        assertEquals(0, scn.GetPower(clanker));
        scn.MoveLocationToTable(geonosis);
        assertEquals(1, scn.GetPower(clanker));
        // Utapau has the [Separatist] icon on its other side only
        scn.MoveLocationToTable(utapau);
        assertEquals(1, scn.GetPower(clanker));
    }

    private boolean MayDrain(boolean alone) {
        var scn = GetScenario();
        var clanker = scn.GetDSCard("clanker");
        var clanker2 = scn.GetDSCard("clanker2");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, clanker);
        if (!alone) scn.MoveCardsToLocation(site, clanker2);
        scn.SkipToPhase(Phase.CONTROL);
        return scn.DSForceDrainAvailable(site);
    }

    @Test
    public void B1ClankerOwnerMayNotForceDrainHereWhileAlone() {
        assertFalse(MayDrain(true));
        assertTrue(MayDrain(false));
    }

    @Test
    public void B1ClankerIsImmuneToAbyssinOrnament() {
        var scn = GetScenario();
        var clanker = scn.GetDSCard("clanker");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var ornament = scn.GetDSCard("ornament");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, clanker, stormtrooper);
        scn.MoveCardsToDSHand(ornament);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(ornament);
        assertTrue(scn.DSHasCardChoiceAvailable(stormtrooper));
        assertTrue(scn.DSHasCardChoiceNotAvailable(clanker));
    }
}
