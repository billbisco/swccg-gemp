package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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

public class Card_221_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("lsguard", "1_26");
                }},
                new HashMap<>()
                {{
                    put("well", "221_2");
                    put("gamorrean", "6_105");
                    put("nikto", "6_115");
                    put("hunter", "6_131");
                    put("jabba", "6_109");
                    put("trooper", "1_194");
                    put("xizor", "10_45");
                    put("abyssin", "6_91");
                    put("vader", "1_168");
                }},
                10,
                10,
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
    public void WellGuardedStatsAndKeywordsAreCorrect() {
        /**
         * Title: Well Guarded
         * Side: Dark
         * Type: Effect
         * Uniqueness: Unique
         * Destiny: 6
         * Lore: Most of Jabba’s guards had been sold to the Hutt and were too scared (or too dumb) to leave. Jabba assigned his best guards to watch over his most prized possessions.
         * Game Text: Deploy on table. Your Gamorreans, Niktos, and Weequays are guards. Your guards are forfeit +1.
         *              Your alien leaders with your guard are defense value +1. During battle, may reduce a
         *              character’s defense value by 1 for each of your guards present. [Immune to Alter]
         */
        var scn = GetScenario();

        var card = scn.GetDSCard("well").getBlueprint();

        assertEquals("Well Guarded", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.EFFECT, card.getCardCategory());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_21);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void WellGuardedMakesOwnGamorreansNiktosAndWeequaysGuards() {
        var scn = GetScenario();

        var well = scn.GetDSCard("well");
        var gamorrean = scn.GetDSCard("gamorrean");
        var nikto = scn.GetDSCard("nikto");
        var hunter = scn.GetDSCard("hunter");
        var abyssin = scn.GetDSCard("abyssin");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, gamorrean, nikto, hunter, abyssin);
        assertFalse(scn.HasKeyword(nikto, Keyword.GUARD));
        assertFalse(scn.HasKeyword(hunter, Keyword.GUARD));
        scn.MoveCardsToDSSideOfTable(well);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.HasKeyword(gamorrean, Keyword.GUARD));
        assertTrue(scn.HasKeyword(nikto, Keyword.GUARD));
        assertTrue(scn.HasKeyword(hunter, Keyword.GUARD));
        assertFalse(scn.HasKeyword(abyssin, Keyword.GUARD));
    }

    @Test
    public void WellGuardedAddsOneToForfeitOfOwnGuards() {
        var scn = GetScenario();

        var lsguard = scn.GetLSCard("lsguard");
        var well = scn.GetDSCard("well");
        var gamorrean = scn.GetDSCard("gamorrean");
        var nikto = scn.GetDSCard("nikto");
        var abyssin = scn.GetDSCard("abyssin");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(well);
        scn.MoveCardsToLocation(marketplace, gamorrean, nikto, abyssin, lsguard);
        assertEquals(2, scn.GetForfeit(gamorrean));
        assertEquals(4, scn.GetForfeit(nikto));
        assertEquals(2, scn.GetForfeit(abyssin));
        assertEquals(1, scn.GetForfeit(lsguard));
    }

    @Test
    public void WellGuardedAddsOneToDefenseOfAlienLeaderWithGuard() {
        var scn = GetScenario();

        var lsguard = scn.GetLSCard("lsguard");
        var well = scn.GetDSCard("well");
        var nikto = scn.GetDSCard("nikto");
        var jabba = scn.GetDSCard("jabba");
        var xizor = scn.GetDSCard("xizor");
        var vader = scn.GetDSCard("vader");
        var marketplace = scn.GetDSCard("starting-location");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(well);
        scn.MoveCardsToLocation(marketplace, jabba, lsguard);
        scn.MoveCardsToLocation(chasm, xizor);
        int jabbaDefense = scn.GetDefense(jabba);
        int xizorDefense = scn.GetDefense(xizor);
        int vaderDefense = scn.GetDefense(vader);
        scn.MoveCardsToLocation(marketplace, nikto, vader);
        //test1: an alien leader with your guard, once however many guards
        assertEquals(jabbaDefense + 1, scn.GetDefense(jabba));
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("gamorrean"));
        assertEquals(jabbaDefense + 1, scn.GetDefense(jabba));
        //test2: not a leader elsewhere, nor a character who is not an alien leader
        assertEquals(xizorDefense, scn.GetDefense(xizor));
        assertEquals(6, scn.GetDefense(vader));
    }

    @Test
    public void WellGuardedReducesDefenseByOneForEachGuardPresentOncePerBattle() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var well = scn.GetDSCard("well");
        var nikto = scn.GetDSCard("nikto");
        var gamorrean = scn.GetDSCard("gamorrean");
        var abyssin = scn.GetDSCard("abyssin");
        var hunter = scn.GetDSCard("hunter");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(well);
        scn.MoveCardsToLocation(marketplace, nikto, gamorrean, abyssin, luke, rebel);
        scn.MoveCardsToLocation(scn.GetLSCard("starting-location"), hunter);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardActionAvailable(well));
        int defense = scn.GetDefense(luke);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.DSUseCardAction(well);
        assertTrue(scn.DSHasCardChoicesAvailable(luke, rebel, nikto));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        //two guards are present
        assertEquals(defense - 2, scn.GetDefense(luke));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(well));
    }

    @Test
    public void WellGuardedDoesNotReduceDefenseWithoutGuardPresent() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var well = scn.GetDSCard("well");
        var abyssin = scn.GetDSCard("abyssin");
        var vader = scn.GetDSCard("vader");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(well);
        scn.MoveCardsToLocation(marketplace, abyssin, vader, luke);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(well));
    }
}
