package com.gempukku.swccgo.cards.set1220.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_1220_047_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("blaster", "1_152");
                    put("leia", "1_17");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("reinforcements", "1_251");
                    put("stormtrooper", "1_194");
                    put("path", "1220_47");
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
    public void TheDarkPathStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("path").getBlueprint();

        assertEquals("The Dark Path", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.LEGACY_BLOCK_2);
            add(Icon.EFFECT);        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void TheDarkPathDeploysOnTable() {
        var scn = GetScenario();
        var path = scn.GetDSCard("path");

        scn.StartGame();
        scn.MoveCardsToDSHand(path);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(path));
        scn.DSPlayCard(path);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, path);
    }

    /** Vader battles Luke; Dark Side has the given Force Pile and stops at the point where Dark Side drew its battle destiny. */
    private void yourBattleDestinyJustDrawn(VirtualTableScenario scn, int first, int second, int yourForce) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("path"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(yourForce + 1);
        scn.DrainDSForcePileTo(yourForce + 1);
        scn.PrepareDSDestiny(second);
        scn.PrepareDSDestiny(first);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        passUntilOffered(scn, "Lose destiny card");
    }

    private static void passUntilOffered(VirtualTableScenario scn, String text) {
        for (int i = 0; i < 40 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("path"), text)); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("path"), text));
    }

    private static void finishDraws(VirtualTableScenario scn) {
        scn.PassAllResponses();
        scn.SkipBattleDestinyDraws(false);
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
    }

    @Test
    public void TheDarkPathLosesTheDrawnCardAndRedrawsTheDestiny() {
        var scn = GetScenario();
        yourBattleDestinyJustDrawn(scn, 1, 6, 0);
        scn.DSUseCardAction(scn.GetDSCard("path"), "Lose destiny card");
        finishDraws(scn);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSDestiny(1));
        assertEquals(7, scn.GetDSTotalDestiny()); // Vader adds 1 to his battle destiny
    }

    @Test
    public void TheDarkPathMayBeDeclinedAndTheDestinyStands() {
        var scn = GetScenario();
        yourBattleDestinyJustDrawn(scn, 1, 6, 0);
        finishDraws(scn);
        assertEquals(2, scn.GetDSTotalDestiny());
        assertEquals(0, scn.GetDSLostPileCount());
    }

    @Test
    public void TheDarkPathMayLoseThreeForceForAttritionPlusThreeEvenWithAnEmptyForcePile() {
        var scn = GetScenario();
        yourBattleDestinyJustDrawn(scn, 1, 6, 0);
        assertEquals(0, scn.GetDSForcePileCount());
        scn.DSUseCardAction(scn.GetDSCard("path"), "Lose X Force");
        assertEquals("1", scn.DSGetFirstADParam("min"));
        assertEquals("3", scn.DSGetFirstADParam("max"));
        scn.DSDecided(3);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        finishDraws(scn);
        assertEquals(3, scn.GetDSLostPileCount());
        assertEquals(2 + 3, scn.GetUnpaidLSAttrition());
    }

    @Test
    public void TheDarkPathAttritionIncreasesOnlyByTheForceLost() {
        var scn = GetScenario();
        yourBattleDestinyJustDrawn(scn, 1, 6, 0);
        scn.DSUseCardAction(scn.GetDSCard("path"), "Lose X Force");
        scn.DSDecided(1);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        finishDraws(scn);
        assertEquals(1, scn.GetDSLostPileCount());
        assertEquals(2 + 1, scn.GetUnpaidLSAttrition());
    }

    @Test
    public void TheDarkPathDoesNotRespondToOpponentsDestiny() {
        var scn = GetScenario();
        var path = scn.GetDSCard("path");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(path);
        scn.MoveCardsToLocation(site, scn.GetDSCard("stormtrooper"), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.PrepareLSDestiny(3);
        scn.LSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        for (int i = 0; i < 40 && scn.GetLSTotalDestiny() == 0; i++) {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(path));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(3, scn.GetLSTotalDestiny());
    }

    @Test
    public void TheDarkPathRedrawsAWeaponDestinyDuringBattleButOffersNoAttritionForIt() {
        var scn = GetScenario();
        var path = scn.GetDSCard("path");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(path);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(1);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        passUntilOffered(scn, "Lose destiny card");
        assertFalse(scn.DSCardActionAvailable(path, "Lose X Force"));
        scn.DSUseCardAction(path, "Lose destiny card");
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSDestiny(0)));
        assertTrue(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void TheDarkPathDoesNotRedrawADestinyOutsideBattle() {
        var scn = GetScenario();
        var path = scn.GetDSCard("path");
        var reinforcements = scn.GetDSCard("reinforcements");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(path);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(reinforcements);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.PrepareDSDestiny(2);
        scn.DSPlayCard(reinforcements);
        for (int i = 0; i < 40 && !scn.AwaitingLSControlPhaseActions(); i++) {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(path));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInZone(Zone.USED_PILE, scn.GetDSDestiny(2));
    }
}
