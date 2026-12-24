package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_14_086_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("haako", "14_86");
                    put("vader", "1_168");
                    put("droid", "14_71");
                    put("droid2", "14_72");
                    put("throne", "12_174");
                    put("courtyard", "12_172");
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
    public void RuneHaakoLegalCounselStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("haako").getBlueprint();

        assertEquals("Rune Haako, Legal Counsel", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.NEIMOIDIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.REPUBLIC);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.HAAKO);
        }});
    }

    /** Dark Side battles Luke at the site, drawing 3 (4 with Vader) to Light Side's 0. */
    private void BattleToDamageSegment(VirtualTableScenario scn, PhysicalCardImpl site) {
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(site, luke, vader);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(3);
        scn.PrepareLSDestiny(0);
        scn.SkipToDamageSegment(true);
    }

    @Test
    public void RuneHaakoLegalCounselAddsNumberOfBattleDroidsToAttritionInBattleAtThroneRoom() {
        var scn = GetScenario();
        var haako = scn.GetDSCard("haako");
        var droid = scn.GetDSCard("droid");
        var droid2 = scn.GetDSCard("droid2");
        var throne = scn.GetDSCard("throne");

        scn.StartGame();
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(throne, haako, droid, droid2);
        BattleToDamageSegment(scn, throne);
        assertEquals(4 + 2, scn.GetUnpaidLSAttrition());
    }

    @Test
    public void RuneHaakoLegalCounselAddsBattleDroidsPresentAtBattleSiteInBattleAtRelatedNabooSite() {
        var scn = GetScenario();
        //one battle droid at the Courtyard, one with Haako at the Throne Room
        var haako = scn.GetDSCard("haako");
        var droid = scn.GetDSCard("droid");
        var droid2 = scn.GetDSCard("droid2");
        var throne = scn.GetDSCard("throne");
        var courtyard = scn.GetDSCard("courtyard");

        scn.StartGame();
        scn.MoveLocationToTable(throne);
        scn.MoveLocationToTable(courtyard);
        scn.MoveCardsToLocation(throne, haako, droid2);
        scn.MoveCardsToLocation(courtyard, droid);
        BattleToDamageSegment(scn, courtyard);
        assertEquals(4 + 1, scn.GetUnpaidLSAttrition());
    }

    @Test
    public void RuneHaakoLegalCounselDoesNotAddToAttritionWhileElsewhere() {
        var scn = GetScenario();
        var haako = scn.GetDSCard("haako");
        var droid = scn.GetDSCard("droid");
        var droid2 = scn.GetDSCard("droid2");
        var throne = scn.GetDSCard("throne");
        var courtyard = scn.GetDSCard("courtyard");

        scn.StartGame();
        scn.MoveLocationToTable(throne);
        scn.MoveLocationToTable(courtyard);
        scn.MoveCardsToLocation(courtyard, haako, droid, droid2);
        BattleToDamageSegment(scn, courtyard);
        assertEquals(4, scn.GetUnpaidLSAttrition());
    }

    @Test
    public void RuneHaakoLegalCounselDoesNotAddToAttritionInBattleAtSiteOnAnotherPlanet() {
        var scn = GetScenario();
        var haako = scn.GetDSCard("haako");
        var droid = scn.GetDSCard("droid");
        var droid2 = scn.GetDSCard("droid2");
        var throne = scn.GetDSCard("throne");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(throne, haako);
        scn.MoveCardsToLocation(dsLocation, droid, droid2);
        BattleToDamageSegment(scn, dsLocation);
        assertEquals(4, scn.GetUnpaidLSAttrition());
    }

    @Test
    public void RuneHaakoLegalCounselHasPowerAndDefenseValuePlusTwoWhileWithBattleDroid() {
        var scn = GetScenario();
        //test1: alone or with someone else
        //test2: with one or two battle droids: +2 once
        //test3: not with one at another site
        var haako = scn.GetDSCard("haako");
        var vader = scn.GetDSCard("vader");
        var droid = scn.GetDSCard("droid");
        var droid2 = scn.GetDSCard("droid2");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, haako, vader);
        scn.MoveCardsToLocation(lsLocation, droid, droid2);
        assertEquals(2, scn.GetPower(haako)); //test1
        assertEquals(3, scn.GetDefense(haako));
        scn.MoveCardsToLocation(dsLocation, droid);
        assertEquals(4, scn.GetPower(haako)); //test2
        assertEquals(5, scn.GetDefense(haako));
        scn.MoveCardsToLocation(dsLocation, droid2);
        assertEquals(4, scn.GetPower(haako));
        assertEquals(5, scn.GetDefense(haako));
    }
}
