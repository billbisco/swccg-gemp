package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_043_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("smelled", "3_43");
                    put("ronto", "7_155");
                    put("bantha", "2_76");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("leia", "1_17");
                    put("tzizvvt", "2_22");
                    put("jundland", "106_8");
                }},
                new HashMap<>() {{
                    put("storm", "1_247");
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
    public void IThoughtTheySmelledBadOnTheOutsideStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("smelled").getBlueprint();

        assertEquals("I Thought They Smelled Bad On The Outside", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertEquals("'Hang on, kid. This may smell bad, kid...but it'll keep you warm...until I can get the shelter built...'", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
    }

    private VirtualTableScenario sacrificeAtJundland(String vehicle, String... protect) {
        var scn = GetScenario();
        var site = scn.GetLSCard("jundland");
        var smelled = scn.GetLSCard("smelled");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetLSCard(vehicle), scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetLSCard("leia"));
        scn.MoveCardsToLSHand(smelled);
        scn.MoveCardsToDSHand(scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("storm")));
        scn.DSPass();
        scn.LSPlayCard(smelled, "Sacrifice");
        System.out.println("NOIF 5 "+(scn.LSHasCardChoiceAvailable(scn.GetLSCard(vehicle))));
        if(scn.LSHasCardChoiceAvailable(scn.GetLSCard(vehicle)))
            scn.LSChooseCard(scn.GetLSCard(vehicle));
        var characters = new PhysicalCardImpl[protect.length];
        for(int i = 0; i < protect.length; ++i)
            characters[i] = scn.GetLSCard(protect[i]);
        assertEquals(protect.length, scn.LSGetChoiceMax());
        scn.LSChooseCards(characters);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard(vehicle));
        assertInZone(Zone.USED_PILE, smelled);
        return scn;
    }

    @Test
    public void IThoughtTheySmelledBadOnTheOutsideProtectsOneCharacterFromGravelStormForRestOfTurn() {
        var scn = sacrificeAtJundland("bantha", "luke");
        scn.DSPlayCard(scn.GetDSCard("storm"));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("luke")));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("han"), scn.GetLSCard("leia")));
    }

    @Test
    public void IThoughtTheySmelledBadOnTheOutsideProtectsTwoCharactersIfSacrificingRonto() {
        var scn = sacrificeAtJundland("ronto", "luke", "han");
        for(String title : new String[]{Title.Exposure, Title.Ice_Storm, Title.Frostbite, Title.Gravel_Storm}) {
            assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("luke"), title));
            assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("han"), title));
            assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("leia"), title));
        }
    }

    @Test
    public void IThoughtTheySmelledBadOnTheOutsideProtectionEndsWithTheTurn() {
        var scn = sacrificeAtJundland("bantha", "luke");
        scn.SkipToLSTurn();
        assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("luke"), Title.Gravel_Storm));
    }

    @Test
    public void IThoughtTheySmelledBadOnTheOutsideDoublesTzizvvtsPowerUntilHeMoves() {
        var scn = GetScenario();
        var tzizvvt = scn.GetLSCard("tzizvvt");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("jundland"));
        scn.MoveCardsToLocation(scn.GetLSCard("jundland"), tzizvvt);
        scn.MoveCardsToLSHand(scn.GetLSCard("smelled"));
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("smelled"), "Double Tzizvvt's power");
        System.out.println("NOIF 6 "+(scn.LSHasCardChoiceAvailable(tzizvvt)));
        if(scn.LSHasCardChoiceAvailable(tzizvvt))
            scn.LSChooseCard(tzizvvt);
        scn.PassAllResponses();
        assertEquals(4, scn.GetPower(tzizvvt));

        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(4, scn.GetPower(tzizvvt));
        scn.LSUseCardAction(tzizvvt);
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), tzizvvt);
        assertEquals(2, scn.GetPower(tzizvvt));
    }
}
