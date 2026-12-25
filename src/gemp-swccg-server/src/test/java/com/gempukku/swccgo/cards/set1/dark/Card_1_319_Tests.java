package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_319_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("luke", "1_19");
					put("trooper", "1_28");
					put("blaster", "1_152");
				}},
				new HashMap<>() {{
					put("projector", "1_319");
					put("vader", "1_168");
					put("dbc", "1_284");
				}},
				20,
				20,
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
	public void LaserProjectorStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("projector").getBlueprint();
		assertEquals("Laser Projector", card.getTitle());
		assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		assertEquals(3, card.getDestiny(), scn.epsilon);
		assertEquals(CardSubtype.AUTOMATED, card.getCardSubtype());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.WEAPON);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.WEAPON);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>());
		assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
		assertEquals(Rarity.U2, card.getRarity());
	}

	@Test
	public void LaserProjectorDeploysOnInteriorSiteForTwoForce() {
		var scn = GetScenario();
		var projector = scn.GetDSCard("projector");
		scn.StartGame();
		scn.MoveLocationToTable(scn.GetDSCard("dbc"));
		scn.MoveCardsToDSHand(projector);
		scn.SkipToDSTurn(Phase.DEPLOY);
		int force = scn.GetDSForcePileCount();
		scn.DSDeployCard(projector);
		assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
		scn.DSChooseCard(scn.GetDSCard("dbc"));
		scn.PassAllResponses();
		assertTrue(scn.IsAttachedTo(scn.GetDSCard("dbc"), projector));
		assertEquals(force - 2, scn.GetDSForcePileCount());
	}

	private boolean Hits(int destiny) {
		var scn = GetScenario();
		var site = scn.GetLSStartingLocation();
		var luke = scn.GetLSCard("luke");
		scn.StartGame();
		scn.MoveCardsToLocation(site, luke, scn.GetDSCard("vader"));
		scn.AttachCardsTo(site, scn.GetDSCard("projector"));
		scn.SkipToDSTurn(Phase.BATTLE);
		scn.DSInitiateBattle(site);
		scn.PassAllResponses();
		int force = scn.GetDSForcePileCount();
		scn.DSUseCardAction(scn.GetDSCard("projector"));
		scn.DSChooseCard(luke);
		scn.PrepareDSDestiny(destiny);
		scn.PassAllResponses();
		assertEquals(force, scn.GetDSForcePileCount());
		return luke.isHit();
	}

	@Test
	public void LaserProjectorHitsWhenDestinyMinusOneIsMoreThanDefenseValue() {
		//defense value 4
		assertTrue(Hits(6));
		assertFalse(Hits(5));
	}

	@Test
	public void LaserProjectorMayBeTargetedByWeaponAsDefenseValueOne() {
		var scn = GetScenario();
		var site = scn.GetLSStartingLocation();
		var projector = scn.GetDSCard("projector");
		scn.StartGame();
		scn.MoveCardsToLocation(site, scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
		scn.AttachCardsTo(site, projector);
		scn.AttachCardsTo(scn.GetLSCard("trooper"), scn.GetLSCard("blaster"));
		scn.SkipToLSTurn(Phase.BATTLE);
		scn.LSActivateForceCheat(2);
		scn.LSInitiateBattle(site);
		scn.PassAllResponses();
		scn.LSUseCardAction(scn.GetLSCard("blaster"));
		assertTrue(scn.LSHasCardChoicesAvailable(projector, scn.GetDSCard("vader")));
		scn.LSChooseCard(projector);
		scn.PrepareLSDestiny(2);
		scn.PassAllResponses();
		assertTrue(projector.isHit() || projector.getZone() == Zone.TOP_OF_LOST_PILE);
	}
}
