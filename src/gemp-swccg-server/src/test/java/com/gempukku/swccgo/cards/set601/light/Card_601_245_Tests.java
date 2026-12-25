package com.gempukku.swccgo.cards.set601.light;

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

public class Card_601_245_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("club", "601_245");
                    put("rebel", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("jquille", "6_110");
                }},
                20,
                20,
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
    public void CoruscantNightClubStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("club").getBlueprint();

        assertEquals("Coruscant: Night Club", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.EPISODE_I);
            add(Icon.LEGACY_BLOCK_5);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
    }

    @Test
    public void CoruscantNightClubYourCharactersHereAreDefenseValueMinusOne() {
        var scn = GetScenario();
        var club = scn.GetLSCard("club");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        //test1: elsewhere; test2: both players' characters here
        scn.StartGame();
        scn.MoveLocationToTable(club);
        scn.MoveCardsToLocation(dsSite, luke, trooper);
        int luke1 = scn.GetDefense(luke);
        int trooper1 = scn.GetDefense(trooper);
        assertEquals(4, luke1); //test1
        scn.MoveCardsToLocation(club, luke, trooper);
        assertEquals(luke1 - 1, scn.GetDefense(luke)); //test2
        assertEquals(trooper1 - 1, scn.GetDefense(trooper)); //test2
    }

    private VirtualTableScenario JQuilleBattles(boolean here) {
        var scn = GetScenario();
        var site = here ? scn.GetLSCard("club") : scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("club"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("jquille"), scn.GetLSCard("rebel"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassForceUseResponses();
        return scn;
    }

    @Test
    public void CoruscantNightClubYourCharactersHereMayNotBeExcludedFromBattle() {
        //test1: elsewhere J'Quille excludes the Rebel; test2: not here
        var scn = JQuilleBattles(false);
        var rebel = scn.GetLSCard("rebel");
        var jquille = scn.GetDSCard("jquille");
        scn.DSUseCardAction(jquille);
        scn.DSChooseCard(rebel);
        scn.PassAllResponses();
        assertFalse(scn.IsParticipatingInBattle(rebel)); //test1
        scn = JQuilleBattles(true);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("rebel"))); //test2
        assertTrue(scn.AwaitingDSWeaponsSegmentActions()); //test2
    }
}
