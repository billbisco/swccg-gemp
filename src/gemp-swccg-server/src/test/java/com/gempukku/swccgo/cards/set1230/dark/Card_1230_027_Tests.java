package com.gempukku.swccgo.cards.set1230.dark;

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

public class Card_1230_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jess", "6_21");
                    put("lsChamber", "6_81");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("den", "1230_27");
                    put("vizam", "1230_20");
                    put("dsChamber", "6_162");
                    put("vader", "1_168");
                    put("reeyees", "6_121");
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
    public void DenOfThievesStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("den").getBlueprint();
        assertEquals("Den Of Thieves", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void DenOfThievesDeploysOnTable() {
        var scn = GetScenario();
        var den = scn.GetDSCard("den");
        scn.StartGame();
        scn.MoveCardsToDSHand(den);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(den));
        scn.DSPlayCard(den);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, den);
    }

    private int forfeitAfterJessCharms(VirtualTableScenario scn, boolean withDen) {
        var site = scn.GetLSStartingLocation();
        var jess = scn.GetLSCard("jess");
        var alien = scn.GetDSCard("vizam");
        scn.StartGame();
        if (withDen) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("den"));
        }
        scn.MoveCardsToLocation(site, jess, alien);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        int before = scn.GetForfeit(alien);
        scn.LSUseCardAction(jess);
        if (scn.LSHasCardChoiceAvailable(alien)) {
            scn.LSChooseCard(alien);
        }
        scn.PassAllResponses();
        return scn.GetForfeit(alien) - before;
    }

    @Test
    public void DenOfThievesYourAliensOfAbilityLessThanThreeMayNotHaveTheirForfeitReduced() {
        var scn = GetScenario();
        assertEquals(0, forfeitAfterJessCharms(scn, true));
    }

    @Test
    public void DenOfThievesForfeitIsReducedWithoutIt() {
        var scn = GetScenario();
        assertTrue(forfeitAfterJessCharms(scn, false) < 0);
    }

    private int battleDestinyAt(VirtualTableScenario scn, boolean plotterThere) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("den"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("obi"));
        scn.MoveCardsToLocation(plotterThere ? site : scn.GetLSStartingLocation(), scn.GetDSCard("reeyees"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(1);
        scn.DSInitiateBattle(site);
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.PrepareLSDestiny(3);
        scn.PrepareDSDestiny(3);
        scn.DSChooseYes();
        scn.PassAllResponses();
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(3, scn.GetLSTotalDestiny());
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void DenOfThievesAddsOneToYourBattleDestinyDrawsWithACharacterPlottingToKillJabba() {
        var scn = GetScenario();
        // Vader adds 1 himself
        assertEquals(3 + 1 + 1, battleDestinyAt(scn, true));
    }

    @Test
    public void DenOfThievesDoesNotAddWhenThatCharacterIsElsewhere() {
        var scn = GetScenario();
        assertEquals(3 + 1, battleDestinyAt(scn, false));
    }

    @Test
    public void DenOfThievesMayLoseOneForceToRaiseYourConvertedJabbasPalaceSite() {
        var scn = GetScenario();
        var den = scn.GetDSCard("den");
        var yours = scn.GetDSCard("dsChamber");
        var theirs = scn.GetLSCard("lsChamber");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(den);
        scn.MoveLocationToTable(yours);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(den, "Raise"));
        scn.MoveCardsToLSHand(theirs);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployLocation(theirs);
        scn.PassAllResponses();
        assertInZone(Zone.CONVERTED_LOCATIONS, yours);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(den, "Raise");
        if (scn.DSHasCardChoiceAvailable(theirs)) {
            scn.DSChooseCard(theirs);
        }
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, yours);
        assertEquals(1, scn.GetDSLostPileCount());
    }
}
