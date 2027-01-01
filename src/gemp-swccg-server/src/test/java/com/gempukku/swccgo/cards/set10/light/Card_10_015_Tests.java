package com.gempukku.swccgo.cards.set10.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_10_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("journal", "10_15");
                    put("luke", "1_19");
                    put("obi", "1_21");
                    put("leia", "1_17");
                    put("saber", "3_71");
                    put("jediSaber", "1_155");
                    put("rifle", "1_153");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("vaderSaber", "1_324");
                    put("disarmed", "1_214");
                    put("decree", "5_120");
                    put("ralltiir", "2_148");
                    put("dantooine", "1_282");
                    put("stormtrooper", "1_194");
                    put("tie", "1_304");
                    put("tie2", "1_304");
                }},
                15,
                15,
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
    public void ObiWansJournalStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("journal").getBlueprint();

        assertEquals("Obi-Wan's Journal", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.REFLECTIONS_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
    }

    @Test
    public void ObiWansJournalDeploysOnlyOnLukeOrObiWan() {
        var scn = GetScenario();
        var journal = scn.GetLSCard("journal");
        var luke = scn.GetLSCard("luke");
        var obi = scn.GetLSCard("obi");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, obi, leia);
        scn.MoveCardsToLSHand(journal);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(journal);
        assertTrue(scn.LSHasCardChoicesAvailable(luke, obi));
        assertFalse(scn.LSHasCardChoiceAvailable(leia));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, journal));
    }

    /** Vader targets Obi-Wan with his lightsaber; Luke carries the Journal and the given weapon. */
    private void FireAtObiWan(VirtualTableScenario scn, PhysicalCardImpl weapon) {
        var site = scn.GetDSStartingLocation();
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToLocation(site, luke, scn.GetLSCard("obi"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(luke, scn.GetLSCard("journal"), weapon);
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("vaderSaber"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        scn.PrepareDSDestiny(4);
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(scn.GetDSCard("vaderSaber"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("obi"));
        scn.PassResponses("Fire ");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        if (scn.DSDecisionAvailable("ptional responses"))
            scn.DSPass();
    }

    @Test
    public void ObiWansJournalCharacterWithUniqueLightsaberCancelsWeaponDestinyOncePerBattle() {
        var scn = GetScenario();
        var journal = scn.GetLSCard("journal");
        var luke = scn.GetLSCard("luke");
        var obi = scn.GetLSCard("obi");
        var saber = scn.GetLSCard("saber");

        scn.StartGame();
        FireAtObiWan(scn, saber);
        scn.LSUseCardAction(journal, "Cancel weapon destiny");
        scn.LSChooseCard(luke);
        scn.PassAllResponses();

        assertFalse(obi.isHit());
    }

    @Test
    public void ObiWansJournalCharacterWithNonUniqueLightsaberMayNotCancelWeaponDestiny() {
        var scn = GetScenario();
        var journal = scn.GetLSCard("journal");
        var obi = scn.GetLSCard("obi");
        var jediSaber = scn.GetLSCard("jediSaber");

        scn.StartGame();
        FireAtObiWan(scn, jediSaber);

        assertFalse(scn.LSActionAvailable("Cancel weapon destiny"));
        scn.PassAllResponses();
        assertTrue(obi.isHit());
    }

    @Test
    public void ObiWansJournalCharacterWithUniqueLightsaberMayNotBeDisarmed() {
        var scn = GetScenario();
        var journal = scn.GetLSCard("journal");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var obi = scn.GetLSCard("obi");
        var saber = scn.GetLSCard("saber");
        var rifle = scn.GetLSCard("rifle");
        var vader = scn.GetDSCard("vader");
        var vaderSaber = scn.GetDSCard("vaderSaber");
        var disarmed = scn.GetDSCard("disarmed");

        //test1: Leia with a blaster rifle can be Disarmed
        //test2: Luke with Anakin's Lightsaber cannot
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, leia, vader);
        scn.AttachCardsTo(luke, journal, saber);
        scn.AttachCardsTo(leia, rifle);
        scn.AttachCardsTo(vader, vaderSaber);
        scn.MoveCardsToDSHand(disarmed);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(disarmed);
        assertTrue(scn.DSHasCardChoiceAvailable(leia)); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(luke)); //test2
    }

    /** Dark Side controls a planet site and two systems with Imperial Decree; Luke Force drains with Anakin's Lightsaber. */
    private int ForceDrainAgainstImperialDecree(boolean withJournal) {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("ralltiir"));
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("stormtrooper"));
        scn.MoveCardsToLocation(scn.GetDSCard("ralltiir"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("tie2"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("decree"));
        scn.MoveCardsToLocation(site, luke);
        scn.AttachCardsTo(luke, saber);
        if (withJournal)
            scn.AttachCardsTo(luke, scn.GetLSCard("journal"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        scn.DSPass();
        scn.LSUseCardAction(saber);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Force to lose");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void ObiWansJournalLightsaberForceDrainModifierMayNotBeCanceled() {
        var scn = GetScenario();

        //test1: Imperial Decree cancels the bonus without the Journal
        //test2: not with it
        assertEquals(1, ForceDrainAgainstImperialDecree(false)); //test1
        assertEquals(2, ForceDrainAgainstImperialDecree(true)); //test2
    }
}
