package com.gempukku.swccgo.cards.set8.light;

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

public class Card_8_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("effect", "8_41");
                    put("chewie", "2_3");
                    put("han", "1_11");
                    put("bowcaster", "8_86");
                    put("lifedebt", "6_70");
                    put("falcon", "1_143");
                    put("vision", "4_68");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("sense", "1_267");
                    put("trooper", "1_194");
                }},
                10, 10,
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
    public void ThatsOneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("effect").getBlueprint();

        assertEquals("That's One", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("Considering the life debt he owed to Han and his personal commitment to the Rebel Alliance, Chewie quickly volunteered to fly the stolen shuttle to Endor.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private VirtualTableScenario onChewieAt(boolean exterior, String... rebels) {
        var scn = GetScenario();
        var site = exterior ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("chewie"));
        scn.AttachCardsTo(scn.GetLSCard("chewie"), scn.GetLSCard("effect"));
        for(String rebel : rebels)
            scn.MoveCardsToLocation(site, scn.GetLSCard(rebel));
        scn.LSActivateForceCheat(4);
        return scn;
    }

    private float chewieImmunity(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("chewie"));
    }

    @Test
    public void ThatsOneDeploysOnlyOnChewie() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        scn.StartGame();
        scn.MoveCardsToLSHand(effect);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(effect));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("chewie"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(effect);
        System.out.println("NOIF 2 "+(scn.LSDecisionAvailable("Choose where to deploy")));
        if(scn.LSDecisionAvailable("Choose where to deploy"))
            scn.LSChooseCard(scn.GetLSCard("chewie"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("chewie"), effect));
    }

    @Test
    public void ThatsOneMakesChewieImmuneToAttritionLessThanFourAtExteriorSitesOnly() {
        assertEquals(4, chewieImmunity(onChewieAt(true)), 0.001);
        assertEquals(0, chewieImmunity(onChewieAt(false)), 0.001);
    }

    private float vaderForfeitAfterBowcaster(String companion) {
        // Vader has defense value 6: 2 + 3 needs 1 added to each destiny
        var scn = onChewieAt(true, companion);
        var site = scn.GetDSStartingLocation();
        scn.AttachCardsTo(scn.GetLSCard("chewie"), scn.GetLSCard("bowcaster"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(scn.GetLSCard("bowcaster"));
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        return scn.GetForfeit(scn.GetDSCard("vader"));
    }

    @Test
    public void ThatsOneAddsOneToEachOfChewiesWeaponDestinyDrawsWhileWithHan() {
        assertEquals(0, vaderForfeitAfterBowcaster("han"), 0.001);
    }

    @Test
    public void ThatsOneDoesNotAddToChewiesWeaponDestinyWithoutHan() {
        assertEquals(8, vaderForfeitAfterBowcaster("luke"), 0.001);
    }

    @Test
    public void ThatsOneMakesLifeDebtUsedInterruptDuringBattleWithHan() {
        var scn = onChewieAt(true, "han");
        var site = scn.GetDSStartingLocation();
        var lifeDebt = scn.GetLSCard("lifedebt");
        scn.MoveCardsToLSHand(lifeDebt);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.LSPlayCard(lifeDebt, "Add two battle destiny");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, lifeDebt);
    }

    @Test
    public void ThatsOneLeavesLifeDebtLostInterruptOutsideBattle() {
        var scn = onChewieAt(true, "han");
        var lifeDebt = scn.GetLSCard("lifedebt");
        scn.MoveCardsToLSHand(lifeDebt);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(lifeDebt);
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("falcon"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, lifeDebt);
    }

    private boolean senseOfferedAgainstVisoredVision(boolean effectOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("chewie"));
        if(effectOnTable)
            scn.AttachCardsTo(scn.GetLSCard("chewie"), scn.GetLSCard("effect"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.MoveCardsToLSHand(scn.GetLSCard("vision"));
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("vision"));
        scn.LSChoose("A Few Maneuvers");
        return scn.DSAnyDecisionsAvailable() && scn.ActionAvailable(scn.DS, scn.GetDSCard("sense"), "Draw destiny");
    }

    @Test
    public void ThatsOneMakesVisoredVisionImmuneToSense() {
        assertTrue(senseOfferedAgainstVisoredVision(false));
        assertFalse(senseOfferedAgainstVisoredVision(true));
    }
}
