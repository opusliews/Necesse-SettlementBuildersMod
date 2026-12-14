package opus.blueprint;

import necesse.engine.registries.ItemRegistry;
import necesse.engine.registries.ObjectRegistry;
import necesse.level.gameObject.GameObject;
import necesse.level.gameObject.WallTorchObject;
import necesse.level.gameObject.WallWindowObject;
import necesse.level.gameObject.furniture.FlowerObject;

public final class BlueprintObjectMaterialResolver {
	private BlueprintObjectMaterialResolver() {
	}

	public static boolean isPottedFlowerObject(String objectID) {
		GameObject object = objectID == null ? null : ObjectRegistry.getObject(objectID);
		return object instanceof FlowerObject;
	}

	/**
	 * A wall window (e.g. "woodwindow") is not placed on its own: vanilla turns an existing wall of
	 * the same type into the window with the generic "wallwindow" item, and only where walls support it.
	 */
	public static boolean isWallWindowObject(String objectID) {
		GameObject object = objectID == null ? null : ObjectRegistry.getObject(objectID);
		return object instanceof WallWindowObject;
	}

	public static String getPlacementPrerequisiteItemID(String objectID) {
		if (isPottedFlowerObject(objectID)) {
			return "flowerpot";
		}

		GameObject object = objectID == null ? null : ObjectRegistry.getObject(objectID);

		if (object instanceof WallWindowObject) {
			return ((WallWindowObject)object).wallObject.getStringID();
		}

		return null;
	}

	public static boolean isPlacementPrerequisite(String currentObjectID, String wantedObjectID) {
		String prerequisiteItemID = getPlacementPrerequisiteItemID(wantedObjectID);
		return prerequisiteItemID != null && prerequisiteItemID.equals(currentObjectID);
	}

	public static String getMaterialItemID(String objectID) {
		if (objectID == null) {
			return null;
		}

		int directItemID = ItemRegistry.getItemID(objectID);

		if (directItemID >= 0 && ItemRegistry.isObtainable(directItemID)) {
			return objectID;
		}

		GameObject object = ObjectRegistry.getObject(objectID);

		if (object instanceof WallTorchObject) {
			String sourceItemID = ((WallTorchObject)object).getItemDroppedStringID();
			int sourceItemNumericID = sourceItemID == null ? -1 : ItemRegistry.getItemID(sourceItemID);

			if (sourceItemNumericID >= 0 && ItemRegistry.isObtainable(sourceItemNumericID)) {
				return sourceItemID;
			}
		}

		// A placed window (e.g. "woodwindow", shown as "Wall Window (Wood Wall)") has no item of its own:
		// vanilla places it with the generic "wallwindow" item and drops that item when it is broken.
		// The wall it replaces is charged separately as its placement prerequisite.
		if (object instanceof WallWindowObject) {
			return "wallwindow";
		}

		return objectID;
	}
}
