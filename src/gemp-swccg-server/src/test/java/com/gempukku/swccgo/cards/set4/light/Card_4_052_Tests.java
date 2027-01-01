package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_052_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("feeling", "4_52");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("stun", "1_268");
                    put("vader", "1_168");
                    put("luuke", "1_223");
                    put("presence", "1_227");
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
    public void IHaveABadFeelingAboutThisStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("feeling").getBlueprint();

        assertEquals("I Have A Bad Feeling About This", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    @Test
    public void IHaveABadFeelingAboutThisRetargetsInterruptToAnotherTargetOnTheSameSideOfTheForce() {
        var scn = GetScenario();
        var feeling = scn.GetLSCard("feeling");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var stun = scn.GetDSCard("stun");
        var vader = scn.GetDSCard("vader");

        //test1: only another Light Side character may become the target
        //test2: costs 3 Force and is a Lost Interrupt
        //test3: the new target suffers the Interrupt
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, trooper, vader);
        scn.MoveCardsToLSHand(feeling);
        scn.MoveCardsToDSHand(stun);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.DSPlayCard(stun);
        scn.DSChooseCard(luke);
        scn.PassForceUseResponses();
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(feeling);
        scn.LSChooseCard(luke);
        assertFalse(scn.LSHasCardChoiceAvailable(vader)); //test1
        scn.LSChooseCard(trooper);
        scn.PrepareDSDestiny(7);
        scn.PassAllResponses();

        assertEquals(force - 3, scn.GetLSForcePileCount()); //test2
        assertTrue(scn.GetLSLostPile().contains(feeling));
        assertInHand(trooper); //test3
        assertAtLocation(site, luke);
    }

    @Test
    public void IHaveABadFeelingAboutThisMayNotRetargetWithTwoForce() {
        var scn = GetScenario();
        var feeling = scn.GetLSCard("feeling");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var stun = scn.GetDSCard("stun");

        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, trooper);
        scn.MoveCardsToLSHand(feeling);
        scn.MoveCardsToDSHand(stun);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(2);
        scn.DSPlayCard(stun);
        scn.DSChooseCard(luke);
        scn.PassForceUseResponses();
        scn.LSExpectDecision("ptional responses");

        assertFalse(scn.LSCardPlayAvailable(feeling));
    }

    @Test
    public void IHaveABadFeelingAboutThisMayNotRetargetWithoutAnotherTargetOnTheSameSide() {
        var scn = GetScenario();
        var feeling = scn.GetLSCard("feeling");
        var luke = scn.GetLSCard("luke");
        var stun = scn.GetDSCard("stun");
        var vader = scn.GetDSCard("vader");

        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, vader);
        scn.MoveCardsToLSHand(feeling);
        scn.MoveCardsToDSHand(stun);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.DSPlayCard(stun);
        scn.DSChooseCard(luke);
        scn.PassForceUseResponses();
        scn.LSExpectDecision("ptional responses");

        assertFalse(scn.LSCardPlayAvailable(feeling));
    }

    @Test
    public void IHaveABadFeelingAboutThisRetargetsUtinniEffectOnTable() {
        var scn = GetScenario();
        var feeling = scn.GetLSCard("feeling");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var luuke = scn.GetDSCard("luuke");

        //test1: Luke? Luuuuke! makes a Rebel power -1, or -3 if Luke
        var site = scn.GetDSStartingLocation();
        var otherSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(otherSite, luke, trooper);
        scn.AttachCardsTo(site, luuke);
        luuke.setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, null, luke, Filters.Rebel);
        scn.MoveCardsToLSHand(feeling);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        assertEquals(0, scn.GetPower(luke));
        scn.LSPlayCard(feeling, "Utinni");
        scn.LSChooseCard(luuke);
        scn.LSChooseCard(luke);
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();

        assertEquals(3, scn.GetPower(luke)); //test1
        assertEquals(0, scn.GetPower(trooper));
    }

    @Test
    public void IHaveABadFeelingAboutThisRelocatesEffectOnLocationToAnotherLocation() {
        var scn = GetScenario();
        var feeling = scn.GetLSCard("feeling");
        var presence = scn.GetDSCard("presence");

        //test1: relocated to the other location
        //test2: costs 3 Force
        var site = scn.GetDSStartingLocation();
        var otherSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.AttachCardsTo(site, presence);
        scn.MoveCardsToLSHand(feeling);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(feeling, "Relocate");
        scn.LSChooseCard(presence);
        assertFalse(scn.LSHasCardChoiceAvailable(site));
        scn.LSChooseCard(otherSite);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(otherSite, presence)); //test1
        assertEquals(force - 3, scn.GetLSForcePileCount()); //test2
    }
}
