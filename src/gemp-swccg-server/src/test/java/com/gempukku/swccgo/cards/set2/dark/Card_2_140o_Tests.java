package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_140o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("leader", "2_140o");
                    put("vader", "1_168");
                    put("commander", "2_91");
                    put("stormtrooper", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void StunningLeaderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("leader").getBlueprint();

        assertEquals("Stunning Leader", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void StunningLeaderExcludesAllLeadersAndCharactersWithAbilityMoreThanTwo() {
        var scn = GetScenario();
        var leader = scn.GetDSCard("leader");
        var vader = scn.GetDSCard("vader");
        var commander = scn.GetDSCard("commander");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, commander, stormtrooper, luke, trooper);
        scn.MoveCardsToDSHand(leader);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSInitiateBattle(site);
        scn.PassForceUseResponses();
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(leader);
        scn.PassAllResponses();
        assertFalse(scn.IsParticipatingInBattle(vader));
        assertFalse(scn.IsParticipatingInBattle(commander));
        assertFalse(scn.IsParticipatingInBattle(luke));
        assertTrue(scn.IsParticipatingInBattle(stormtrooper, trooper));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, leader);
    }

    @Test
    public void StunningLeaderMayNotBePlayedAtExteriorSite() {
        var scn = GetScenario();
        var leader = scn.GetDSCard("leader");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, luke);
        scn.MoveCardsToDSHand(leader);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSInitiateBattle(site);
        scn.PassForceUseResponses();
        assertFalse(scn.DSCardPlayAvailable(leader));
    }
}
