package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

public class Card_9_046_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("twilight", "9_46");
                    put("force", "1_116");
                    put("anakin", "9_48");
                    put("ryn", "15_2");
                    put("luke", "1_19");
                    put("fury", "5_29");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("beaten", "5_163");
                    put("presence", "1_240");
                    put("tarkin", "1_179");
                }},
                40, 40,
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
    public void TwilightIsUponMeStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("twilight").getBlueprint();

        assertEquals("Twilight Is Upon Me", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private void playYouAreBeaten(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("twilight"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("beaten"));
        scn.DSActivateForceCheat(3);
        scn.LSActivateForceCheat(4);
    }


    @Test
    public void TwilightIsUponMeDeploysOnTableAndTakesOneOfItsInterruptsOncePerTurn() {
        var scn = GetScenario();
        var twilight = scn.GetLSCard("twilight");
        var force = scn.GetLSCard("force");
        var anakin = scn.GetLSCard("anakin");
        var ryn = scn.GetLSCard("ryn");

        scn.StartGame();
        scn.MoveCardsToLSHand(twilight);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(force, anakin, ryn);
        scn.LSDeployCard(twilight);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, twilight);
        scn.DSPass();
        scn.LSUseCardAction(twilight, "into hand from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount()); //not the Republic Anakin Skywalker character
        scn.LSChooseCard(anakin);
        scn.PassAllResponses();
        assertInZone(Zone.HAND, anakin);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(twilight, "into hand from Reserve Deck"));
    }

    @Test
    public void TwilightIsUponMeCancelsYouAreBeatenForTwoForce() {
        var scn = GetScenario();
        var twilight = scn.GetLSCard("twilight");
        var luke = scn.GetLSCard("luke");
        var beaten = scn.GetDSCard("beaten");
        playYouAreBeaten(scn);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.DSPlayCard(beaten, "Prevent");
        scn.DSChooseCard(luke);
        scn.PassResponses("Use ");
        scn.LSUseCardAction(twilight, "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, beaten);
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void TwilightIsUponMeCannotSaveUncontrollableFuryFromYouAreBeaten() {
        var scn = GetScenario();
        var twilight = scn.GetLSCard("twilight");
        var fury = scn.GetLSCard("fury");
        var beaten = scn.GetDSCard("beaten");
        var vader = scn.GetDSCard("vader");
        playYouAreBeaten(scn);
        scn.AttachCardsTo(vader, fury);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(beaten, "Cancel Uncontrollable Fury");
        scn.DSChooseCard(fury);
        assertFalse(scn.LSCardActionAvailable(twilight));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, fury);
    }

    @Test
    public void TwilightIsUponMeCancelsDarkJediPresence() {
        var scn = GetScenario();
        var twilight = scn.GetLSCard("twilight");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        var presence = scn.GetDSCard("presence");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(twilight);
        scn.MoveCardsToLocation(site, vader, tarkin, luke);
        scn.MoveCardsToDSHand(presence);
        scn.LSActivateForceCheat(4);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        int power = scn.GetDSTotalPower();
        int force = scn.GetLSForcePileCount();
        scn.DSPlayCard(presence);
        scn.DSChooseCard(vader);
        scn.PassResponses("Use ");
        scn.LSUseCardAction(twilight, "Cancel");
        scn.PassAllResponses();
        assertEquals(power, scn.GetDSTotalPower());
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertInZone(Zone.LOST_PILE, presence);
    }
}
