package com.gempukku.swccgo.cards.set5.light;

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

public class Card_5_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hand", "5_12");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("blaster", "1_152");
                    put("hand2", "5_12");
                    put("binoculars", "1_35");
                }},
                new HashMap<>() {{
                    put("disarmed", "1_214");
                    put("disarmed2", "1_214");
                    put("vader", "1_168");
                    put("rifle", "1_312");
                    put("trooper", "1_194");
                    put("garouf", "1_195");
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
    public void BionicHandStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hand").getBlueprint();

        assertEquals("Bionic Hand", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    /** Luke is Disarmed at the start of Light Side's deploy phase, with the hand in Light Side's hand. */
    private VirtualTableScenario lukeDisarmed(int force) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToLSHand(scn.GetLSCard("hand"));
        scn.MoveCardsToDSHand(scn.GetDSCard("disarmed"));
        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, scn.GetLSCard("han"), scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(luke, scn.GetLSCard("blaster"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("rifle"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSDeployCard(scn.GetDSCard("disarmed"));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(2, scn.GetPower(luke));
        assertTrue(luke.isDisarmed());
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        scn.PassControlActions();
        return scn;
    }

    private VirtualTableScenario lukeWithBionicHand() {
        var scn = lukeDisarmed(2);
        scn.LSDeployCard(scn.GetLSCard("hand"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("han")));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void BionicHandDeploysOnDisarmedCharacterForTwoForceAndCancelsDisarmingCard() {
        var scn = lukeWithBionicHand();
        var luke = scn.GetLSCard("luke");
        assertTrue(scn.IsAttachedTo(luke, scn.GetLSCard("hand")));
        assertEquals(0, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("disarmed"));
        assertFalse(luke.isDisarmed());
        assertEquals(4, scn.GetPower(luke));
    }

    @Test
    public void BionicHandMayNotDeployWithOneForceOrWithoutDisarmedCharacter() {
        var scn = lukeDisarmed(1);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("hand")));

        var notDisarmed = GetScenario();
        notDisarmed.MoveCardsToLSHand(notDisarmed.GetLSCard("hand"));
        notDisarmed.StartGame();
        notDisarmed.MoveCardsToLocation(notDisarmed.GetDSStartingLocation(), notDisarmed.GetLSCard("luke"));
        notDisarmed.LSActivateForceCheat(3);
        notDisarmed.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(notDisarmed.LSDeployAvailable(notDisarmed.GetLSCard("hand")));
    }

    /** Whether Luke hits Vader with a blaster when drawing the given weapon destiny. */
    private boolean blasterHitsVader(boolean withHand, int destiny) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, scn.GetDSCard("vader"));
        scn.AttachCardsTo(luke, scn.GetLSCard("blaster"));
        if (withHand) {
            scn.AttachCardsTo(luke, scn.GetLSCard("hand"));
        }
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassBattleStartResponses();
        scn.LSUseCardAction(scn.GetLSCard("blaster"));
        scn.PrepareLSDestiny(destiny);
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        return scn.GetDSCard("vader").isHit();
    }

    @Test
    public void BionicHandAddsOneToWeaponDestinyWhenFiringCharacterWeapon() {
        //Vader's defense value is 6
        assertTrue(blasterHitsVader(true, 6));
        assertFalse(blasterHitsVader(true, 5));
        assertFalse(blasterHitsVader(false, 6));
    }

    @Test
    public void BionicHandIsLostIfCharacterIsDisarmedAgain() {
        var scn = lukeWithBionicHand();
        var luke = scn.GetLSCard("luke");
        scn.AttachCardsTo(luke, scn.GetLSCard("blaster"));
        scn.MoveCardsToDSHand(scn.GetDSCard("disarmed2"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSDeployCard(scn.GetDSCard("disarmed2"));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(luke.isDisarmed());
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("hand")));
    }

    @Test
    public void BionicHandAddsToWeaponDestinyOfEachCharacterThatHasOne() {
        //test1: the hand deployed first
        //test2: the hand deployed second
        for (String shooter : new String[]{"han", "luke"}) {
            var scn = GetScenario();
            var site = scn.GetDSStartingLocation();
            var han = scn.GetLSCard("han");
            var luke = scn.GetLSCard("luke");
            var vader = scn.GetDSCard("vader");
            var blaster = scn.GetLSCard("blaster");
            scn.StartGame();
            scn.MoveCardsToLocation(site, han, luke, vader);
            scn.AttachCardsTo(han, scn.GetLSCard("hand2"));
            scn.AttachCardsTo(luke, scn.GetLSCard("hand"));
            scn.AttachCardsTo(scn.GetLSCard(shooter), blaster);
            scn.LSActivateForceCheat(3);
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(site);
            scn.PassBattleStartResponses();
            scn.LSUseCardAction(blaster);
            scn.PrepareLSDestiny(6);
            scn.LSChooseCard(vader);
            scn.PassAllResponses();
            assertTrue(vader.isHit()); //test1 //test2
        }
    }

    private boolean thiefMayTargetDeviceOnLuke(String device) {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, scn.GetDSCard("garouf"));
        scn.AttachCardsTo(luke, scn.GetLSCard(device));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        return scn.DSCardActionAvailable(scn.GetDSCard("garouf"), "Steal/destroy");
    }

    @Test
    public void BionicHandMayNotBeStolenOrDestroyed() {
        assertFalse(thiefMayTargetDeviceOnLuke("hand"));
        assertTrue(thiefMayTargetDeviceOnLuke("binoculars"));
    }
}
